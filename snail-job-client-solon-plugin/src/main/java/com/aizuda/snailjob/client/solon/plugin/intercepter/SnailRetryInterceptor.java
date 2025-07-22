package com.aizuda.snailjob.client.solon.plugin.intercepter;

import static com.aizuda.snailjob.common.core.constant.SystemConstants.YYYY_MM_DD_HH_MM_SS;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.aizuda.snailjob.client.common.cache.GroupVersionCache;
import com.aizuda.snailjob.client.common.properties.SnailJobProperties;
import com.aizuda.snailjob.client.core.MethodResult;
import com.aizuda.snailjob.client.core.RetryCondition;
import com.aizuda.snailjob.client.core.annotation.Propagation;
import com.aizuda.snailjob.client.core.annotation.Retryable;
import com.aizuda.snailjob.client.core.cache.RetryerInfoCache;
import com.aizuda.snailjob.client.core.intercepter.RetrySiteSnapshot;
import com.aizuda.snailjob.client.core.retryer.RetryerInfo;
import com.aizuda.snailjob.client.core.retryer.RetryerResultContext;
import com.aizuda.snailjob.client.core.strategy.RetryStrategy;
import com.aizuda.snailjob.common.core.alarm.AlarmContext;
import com.aizuda.snailjob.common.core.alarm.SnailJobAlarmFactory;
import com.aizuda.snailjob.common.core.context.SnailSpringContext;
import com.aizuda.snailjob.common.core.enums.RetryNotifySceneEnum;
import com.aizuda.snailjob.common.core.enums.RetryResultStatusEnum;
import com.aizuda.snailjob.common.core.model.SnailJobHeaders;
import com.aizuda.snailjob.common.core.util.EnvironmentUtils;
import com.aizuda.snailjob.common.core.util.NetUtil;
import com.aizuda.snailjob.common.log.SnailJobLog;
import com.aizuda.snailjob.server.model.dto.ConfigDTO;
import com.aizuda.snailjob.server.model.dto.ConfigDTO.Notify.Recipient;
import com.google.common.base.Defaults;
import com.google.common.collect.Lists;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.ClassUtils;
import org.noear.solon.Solon;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.aspect.Interceptor;
import org.noear.solon.core.aspect.Invocation;
import org.noear.solon.core.aspect.MethodInterceptor;

/**
 * Solon 适配版重试拦截器
 * <p>
 * 核心功能： 1. 基于注解 @Retryable 实现方法级重试 2. 支持异常匹配和返回值匹配触发重试 3. 支持重试流量标识和隔离 4. 支持重试失败后的降级处理
 * todo  注册拦截器
 *
 * @author opensnail
 * @date 2023-08-23
 */
public class SnailRetryInterceptor implements Interceptor {
    protected static final String AOP_ORDER_CONFIG = "snail-job.aop.order";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
        YYYY_MM_DD_HH_MM_SS);
    // 告警消息模板
    private static final String retryErrorMoreThresholdTextMessageFormatter =
        "<font face=\"微软雅黑\" color=#ff0000 size=4>{}环境 重试组件异常</font>  \n" +
            "> IP:{}  \n" +
            "> 空间ID:{}  \n" +
            "> 名称:{}  \n" +
            "> 时间:{}  \n" +
            "> 异常:{}  \n";



    // 拦截器执行顺序
    private final int order = Solon.cfg()
        .getInt(AOP_ORDER_CONFIG,Integer.MAX_VALUE);



    @Override
    public Object doIntercept(Invocation inv) throws Throwable {
        Retryable retryable = inv.getMethodAnnotation(Retryable.class);
        if (retryable == null) {
            return inv.invoke();
        }
        return invoke(inv);
    }

    /**
     * 核心拦截逻辑
     * <p>
     * 执行流程： 1. 生成跟踪ID 2. 获取重试注解配置 3. 设置方法入口标识（用于重试流量隔离） 4. 执行原始方法 5. 根据执行结果判断是否触发重试 6. 处理重试结果
     */
    public Object invoke(Invocation inv) throws Throwable {
        // 生成唯一跟踪ID用于日志追踪
        String traceId = UUID.randomUUID().toString();
        SnailJobLog.LOCAL.debug("Start entering the around method traceId:[{}]", traceId);

        // 获取方法上的@Retryable注解
        Retryable retryable = inv.getMethodAnnotation(Retryable.class);
        // 获取目标类名（原始类名，非代理类）
        String executorClassName = inv.getTargetClz().getName();
        // 构建方法入口标识（场景_类名）
        String methodEntrance = getMethodEntrance(retryable, executorClassName);

        // ===== 1. 设置重试入口标识 =====
        if (Propagation.REQUIRES_NEW.equals(retryable.propagation())) {
            // 如果是新事务传播级别，且当前不是入口
            if (!RetrySiteSnapshot.isMethodEntrance(methodEntrance)) {
                // 挂起已有重试上下文（支持嵌套重试）
                if (RetrySiteSnapshot.isRunning()
                    && RetrySiteSnapshot.getStage()
                    == RetrySiteSnapshot.EnumStage.LOCAL.getStage()) {
                    RetrySiteSnapshot.suspend();
                    RetrySiteSnapshot.removeAll();
                }
                // 设置新入口标识
                RetrySiteSnapshot.setMethodEntrance(methodEntrance);
            }
        } else if (!RetrySiteSnapshot.existedMethodEntrance()) {
            // 如果不存在入口则设置
            RetrySiteSnapshot.setMethodEntrance(methodEntrance);
        } else {
            SnailJobLog.LOCAL.debug("No need to set entrance signs:[{}]", traceId);
        }

        Throwable throwable = null;
        Object result = null;
        RetryerResultContext retryerResultContext = null;
        try {
            // ===== 2. 执行原始方法 =====
            result = inv.invoke();
        } catch (Throwable t) {
            // 捕获执行异常
            throwable = t;
        } finally {
            SnailJobLog.LOCAL.debug(
                "Start retrying. traceId:[{}] scene:[{}] executorClassName:[{}]", traceId,
                retryable.scene(), executorClassName);

            // ===== 3. 判断是否触发重试 =====
            retryerResultContext = doHandlerRetry(inv, traceId, retryable, executorClassName,
                methodEntrance, throwable, result);
        }

        SnailJobLog.LOCAL.debug("Method return value is [{}]. traceId:[{}]", result, traceId,
            throwable);

        // ===== 4. 处理重试结果 =====
        if (Objects.nonNull(retryerResultContext)) {
            // 重试成功：返回重试结果
            if (retryerResultContext.getRetryResultStatusEnum().getStatus()
                .equals(RetryResultStatusEnum.SUCCESS.getStatus())) {
                return retryerResultContext.getResult();
            }
            // 重试失败且配置不抛异常：执行降级处理
            else if (!retryable.isThrowException() && Objects.nonNull(throwable)) {
                return retryFailHandle(inv, retryable, executorClassName, throwable, traceId,
                    retryerResultContext);
            }
        }
        // ===== 5. 清理重试上下文 =====
        if ((RetrySiteSnapshot.isMethodEntrance(methodEntrance)
            && !RetrySiteSnapshot.isRunning())) {
            RetrySiteSnapshot.removeAll();
        }

        // 原始异常处理
        if (throwable != null) {
            throw throwable;
        } else {
            return result;
        }
    }

    /**
     * 适配器：将Solon的Invocation适配为类似Spring的MethodInvocation
     * <p>
     * 目的：兼容原有重试策略接口（RetryStrategy.openRetry）
     */
    static class MethodInvocationAdapter {

        private final Invocation inv;

        public MethodInvocationAdapter(Invocation inv) {
            this.inv = inv;
        }

        // 获取被拦截方法
        public Method getMethod() {
            return inv.method().getMethod();
        }

        // 获取目标对象实例
        public Object getThis() {
            return inv.target();
        }

        // 获取方法参数
        public Object[] getArguments() {
            return inv.args();
        }

        // 执行原始方法（解包InvocationTargetException）
        public Object invoke() throws Throwable {
            try {
                return inv.invoke();
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        }
    }

    /**
     * 发送组件异常告警
     */
    private void sendMessage(Exception e) {
        try {
            // 获取告警配置
            ConfigDTO.Notify notify = GroupVersionCache.getRetryNotifyAttribute(
                RetryNotifySceneEnum.CLIENT_COMPONENT_ERROR.getNotifyScene());

            if (Objects.nonNull(notify)) {
                // 从Solon容器获取配置
                SnailJobProperties snailJobProperties = SnailSpringContext.getBean(
                    SnailJobProperties.class);
                if (Objects.isNull(snailJobProperties)) {
                    return;
                }

                // 遍历接收人并发送告警
                List<Recipient> recipients = Optional.ofNullable(notify.getRecipients()).orElse(
                    Lists.newArrayList());
                for (final Recipient recipient : recipients) {
                    AlarmContext context = AlarmContext.build()
                        .text(retryErrorMoreThresholdTextMessageFormatter,
                            EnvironmentUtils.getActiveProfile(),  // 环境
                            NetUtil.getLocalIpStr(),              // IP
                            snailJobProperties.getNamespace(),    // 空间ID
                            snailJobProperties.getGroup(),        // 组名
                            LocalDateTime.now().format(formatter), // 时间
                            e.getMessage())                       // 异常信息
                        .title("retry component handling exception:[{}]",
                            snailJobProperties.getGroup())
                        .notifyAttribute(recipient.getNotifyAttribute());

                    // 异步发送告警
                    Optional.ofNullable(
                            SnailJobAlarmFactory.getAlarmType(recipient.getNotifyType()))
                        .ifPresent(alarm -> alarm.asyncSendMessage(context));
                }
            }
        } catch (Exception e1) {
            SnailJobLog.LOCAL.error("Client failed to send component exception alert.", e1);
        }
    }

    /**
     * 构建方法入口标识
     */
    public String getMethodEntrance(Retryable retryable, String executorClassName) {
        if (Objects.isNull(retryable)) {
            return StrUtil.EMPTY;
        }
        return retryable.scene().concat("_").concat(executorClassName);
    }

    /**
     * 根据返回值判断是否需要重试
     */
    private boolean retryIfResult(Object result, Retryable retryable, String traceId,
        String executorClassName) {
        try {
            Class<? extends RetryCondition> retryConditionClass = retryable.retryIfResult();
            // 检查是否配置了返回值重试条件
            if (Objects.nonNull(retryConditionClass) && !retryConditionClass.isAssignableFrom(
                RetryCondition.NoRetry.class)) {
                // 实例化条件类并判断
                RetryCondition retryCondition = retryConditionClass.getDeclaredConstructor()
                    .newInstance();
                return retryCondition.shouldRetry(result);
            }
        } catch (Throwable e) {
            SnailJobLog.LOCAL.debug(
                "Retry condition fail. traceId:[{}] scene:[{}] executorClassName:[{}]", traceId,
                retryable.scene(), executorClassName);
        }
        return false;
    }

    /**
     * 判断是否触发重试处理
     * <p>
     * 触发条件（全部满足）： 1. 当前是方法入口 2. 没有正在运行的重试任务 3. 存在异常或返回值满足重试条件 4. 不是重试流量 5. 没有特殊状态码 6. 异常匹配规则
     */
    private RetryerResultContext doHandlerRetry(Invocation invocation, String traceId,
        Retryable retryable,
        String executorClassName, String methodEntrance, Throwable throwable, Object result) {

        boolean shouldRetry =
            RetrySiteSnapshot.isMethodEntrance(methodEntrance)  // 条件1
                && !RetrySiteSnapshot.isRunning()                    // 条件2
                && (Objects.nonNull(throwable)                      // 条件3a
                || retryIfResult(result, retryable, traceId, executorClassName) // 条件3b
                && !RetrySiteSnapshot.isRetryFlow()                  // 条件4
                && !RetrySiteSnapshot.isRetryForStatusCode()         // 条件5
                && retryIfException(throwable,                      // 条件6
                RetryerInfoCache.get(retryable.scene(), executorClassName)));

        if (!shouldRetry) {
            // 记录不触发重试的原因（调试日志）
            logSkipReason(traceId, methodEntrance, throwable, retryable, executorClassName);
            return null;
        }

        // 满足条件，开启重试
        return openRetry(invocation, traceId, retryable, executorClassName, throwable);
    }

    /**
     * 记录跳过重试的原因
     */
    private void logSkipReason(String traceId, String methodEntrance, Throwable throwable,
        Retryable retryable, String executorClassName) {
        if (!RetrySiteSnapshot.isMethodEntrance(methodEntrance)) {
            SnailJobLog.LOCAL.debug(
                "Non-method entry does not enable local retries. traceId:[{}] [{}]", traceId,
                RetrySiteSnapshot.getMethodEntrance());
        } else if (RetrySiteSnapshot.isRunning()) {
            SnailJobLog.LOCAL.debug(
                "Existing running retry tasks do not enable local retries. traceId:[{}] [{}]",
                traceId,
                RetrySiteSnapshot.EnumStage.valueOfStage(RetrySiteSnapshot.getStage()));
        } else if (Objects.isNull(throwable)) {
            SnailJobLog.LOCAL.debug("No exception, no local retries. traceId:[{}]", traceId);
        } else if (RetrySiteSnapshot.isRetryFlow()) {
            SnailJobLog.LOCAL.debug(
                "Retry traffic does not enable local retries. traceId:[{}] [{}]", traceId,
                RetrySiteSnapshot.getRetryHeader());
        } else if (RetrySiteSnapshot.isRetryForStatusCode()) {
            SnailJobLog.LOCAL.debug(
                "Existing exception retry codes do not enable local retries. traceId:[{}]",
                traceId);
        } else if (!retryIfException(throwable,
            RetryerInfoCache.get(retryable.scene(), executorClassName))) {
            SnailJobLog.LOCAL.debug("Exception mismatch. traceId:[{}]", traceId);
        } else {
            SnailJobLog.LOCAL.debug(
                "Unknown situations do not enable local retry scenarios. traceId:[{}]",
                traceId);
        }
    }

    /**
     * 开启重试流程
     */
    private RetryerResultContext openRetry(Invocation point, String traceId, Retryable retryable,
        String executorClassName, Throwable throwable) {

        try {
            // 转换为适配器接口
            MethodInvocationAdapter methodInvocationAdapter = new MethodInvocationAdapter(point);

            // 初始化重试头信息
            initHeaders(retryable);
            // 重试策略实现
          RetryStrategy retryStrategy = Solon.context().getBean(RetryStrategy.class) ;
            // 执行重试策略
            RetryerResultContext context = retryStrategy.openRetry(
                retryable.scene(),
                executorClassName,
                methodInvocationAdapter.getArguments()
            );

            // 记录重试结果
            if (RetryResultStatusEnum.SUCCESS.getStatus()
                .equals(context.getRetryResultStatusEnum().getStatus())) {
                SnailJobLog.LOCAL.debug("local retry successful. traceId:[{}] result:[{}]", traceId,
                    context.getResult());
            } else {
                SnailJobLog.LOCAL.debug("local retry result. traceId:[{}] throwable:[{}]", traceId,
                    context.getThrowable());
            }

            return context;
        } catch (Exception e) {
            SnailJobLog.LOCAL.error("retry component handling exception，traceId:[{}]", traceId, e);
            // 发送组件异常告警
            sendMessage(e);
        } finally {
            // 清理重试上下文
            RetrySiteSnapshot.removeAll();
            // 恢复挂起的重试上下文（支持嵌套重试）
            RetrySiteSnapshot.restore();
        }

        return null;
    }

    /**
     * 初始化重试头信息
     */
    private void initHeaders(final Retryable retryable) {
        SnailJobHeaders snailJobHeaders = new SnailJobHeaders();
        snailJobHeaders.setRetry(Boolean.TRUE);  // 标记为重试流量
        snailJobHeaders.setRetryId(IdUtil.getSnowflakeNextIdStr());  // 生成唯一重试ID
        snailJobHeaders.setDdl(GroupVersionCache.getDdl(retryable.scene()));  // 设置重试截止时间
        RetrySiteSnapshot.setRetryHeader(snailJobHeaders);  // 存入线程上下文
    }

    /**
     * 异常匹配规则
     * <p>
     * 规则： 1. 包含列表非空：异常必须是包含列表中的类型 2. 排除列表非空：异常不能是排除列表中的类型 3. 两个列表都为空：匹配所有异常
     */
    private boolean retryIfException(Throwable throwable, RetryerInfo retryerInfo) {
        if (throwable == null) {
            return false;
        }

        Set<Class<? extends Throwable>> exclude = retryerInfo.getExclude();
        Set<Class<? extends Throwable>> include = retryerInfo.getInclude();

        // 规则3：无任何限制
        if (CollUtil.isEmpty(include) && CollUtil.isEmpty(exclude)) {
            return true;
        }

        Class<?> exceptionClass = throwable.getClass();

        // 规则1：检查包含列表
        for (Class<? extends Throwable> e : include) {
            if (e.isAssignableFrom(exceptionClass)) {
                return true;
            }
        }

        // 规则2：检查排除列表
        if (CollUtil.isNotEmpty(exclude)) {
            for (Class<? extends Throwable> e : exclude) {
                if (e.isAssignableFrom(exceptionClass)) {
                    return false;  // 命中排除列表
                }
            }
            return true;  // 未命中排除列表
        }

        return false;
    }

    /**
     * 重试失败处理
     * <p>
     * 处理策略： 1. 尝试使用自定义MethodResult返回结果 2. 基本类型返回默认值 3. 否则返回重试结果
     */
    private static Object retryFailHandle(Invocation invocation, Retryable retryable,
        String executorClassName, Throwable throwable, String traceId,
        RetryerResultContext retryerResultContext) {

        // 转换为方法适配器
        MethodInvocationAdapter adapter = new MethodInvocationAdapter(invocation);
        Method method = adapter.getMethod();

        try {
            // 尝试使用自定义MethodResult
            Class<? extends MethodResult> methodResultClass = retryable.methodResult();
            if (Objects.nonNull(methodResultClass) && !methodResultClass.isAssignableFrom(
                MethodResult.NoMethodResult.class)) {

                MethodResult methodResult = methodResultClass.getDeclaredConstructor()
                    .newInstance();
                // 生成降级结果
                Object resultObj = methodResult.result(
                    retryable.scene(),
                    executorClassName,
                    adapter.getArguments(),
                    throwable
                );

                // 检查类型兼容性
                Class<?> returnType = ClassUtils.primitiveToWrapper(method.getReturnType());
                if (Objects.nonNull(resultObj) && returnType.isAssignableFrom(
                    resultObj.getClass())) {
                    return resultObj;
                }
            }
        } catch (Throwable e) {
            SnailJobLog.LOCAL.debug(
                "Get method result is error. traceId:[{}] scene:[{}] executorClassName:[{}]",
                traceId, retryable.scene(), executorClassName, throwable);
        }

        // 基本类型返回默认值
        if (Objects.isNull(retryerResultContext.getResult()) && method.getReturnType()
            .isPrimitive()) {
            return Defaults.defaultValue(method.getReturnType());
        }

        // 返回重试结果
        return retryerResultContext.getResult();
    }
}