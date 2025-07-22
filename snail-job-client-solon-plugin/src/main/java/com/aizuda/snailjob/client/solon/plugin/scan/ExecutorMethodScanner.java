package com.aizuda.snailjob.client.solon.plugin.scan;


import com.aizuda.snailjob.client.core.IdempotentIdGenerate;
import com.aizuda.snailjob.client.core.Scanner;
import com.aizuda.snailjob.client.core.annotation.ExecutorMethodRegister;
import com.aizuda.snailjob.client.core.callback.complete.RetryCompleteCallback;
import com.aizuda.snailjob.client.core.retryer.RetryerInfo;
import com.aizuda.snailjob.client.core.strategy.ExecutorMethod;
import com.aizuda.snailjob.client.solon.plugin.utils.SolonUtils;
import com.aizuda.snailjob.common.log.SnailJobLog;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.AppContext;
import org.noear.solon.core.BeanWrap;
import com.aizuda.snailjob.client.core.retryer.RetryType;

/**
 * 扫描手动注入重试方法
 *
 * @author: opensnail
 * @date : 2023-05-10 11:10
 */
@Component
@Slf4j
public class ExecutorMethodScanner implements Scanner {

    private final AppContext context;

    public ExecutorMethodScanner(AppContext context) {
        this.context = context;
    }

    @Override
    public List<RetryerInfo> doScan() {
        List<RetryerInfo> retryerInfoList = new ArrayList<>();
        for (BeanWrap beanWrap : context.getWrapsOfType(Object.class)) {
            // 获取原始类（非代理类）
            Class<?> clazz = beanWrap.clz();

            // 检查类是否有 @SnailEndPoint 注解
            ExecutorMethodRegister endPointAnnotation = clazz.getAnnotation(
                ExecutorMethodRegister.class);
            if (endPointAnnotation == null) {
                continue;
            }
            Object bean = beanWrap.get();
            String executorClassName = clazz.getName();
            // 扫描类的方法
            for (Method method : clazz.getDeclaredMethods()) {
                try {
                    // 检查方法是否有 @ExecutorMethodRegister 注解
                    ExecutorMethodRegister executorMethodRegister = method.getAnnotation(
                        ExecutorMethodRegister.class);
                    if (executorMethodRegister == null) {
                        continue;
                    }
                    RetryerInfo retryerInfo = resolvingRetryable(executorMethodRegister, bean);
                    Optional.ofNullable(retryerInfo).ifPresent(retryerInfoList::add);
                } catch (Throwable ex) {
                    SnailJobLog.LOCAL.error("Mapping load exception for {}.{}: {}",
                        executorClassName, method.getName(), ex);
                }
            }
        }
        return retryerInfoList;
    }

    private RetryerInfo resolvingRetryable(ExecutorMethodRegister retryable, Object executor) {

        try {
            // 动态代理 todo
            Class executorNotProxy = SolonUtils.aopProxyClass(executor).getClass();
            String executorClassName = executorNotProxy.getName();
            Class<? extends IdempotentIdGenerate> idempotentIdGenerate = retryable.idempotentId();
            Method executorMethodName = executorNotProxy.getMethod("doExecute", Object.class);
            Class<? extends RetryCompleteCallback> retryCompleteCallback = retryable.retryCompleteCallback();
            boolean async = retryable.async();
            long timeout = retryable.timeout();
            TimeUnit unit = retryable.unit();
            boolean forceReport = retryable.forceReport();

            return new RetryerInfo(retryable.scene(),
                executorClassName,
                new HashSet<>(Collections.emptyList()),
                new HashSet<>(Collections.emptyList()),
                executor,
                executorMethodName,
                RetryType.ONLY_REMOTE,
                1,
                1,
                idempotentIdGenerate,
                retryable.bizNo(),
                (Class<? extends ExecutorMethod>) executor.getClass(),
                Boolean.TRUE,
                retryCompleteCallback,
                async,
                forceReport,
                timeout,
                unit,
                null
            );
        } catch (Exception e) {
            SnailJobLog.LOCAL.error("Error loading retry information for {}: {}",
                executor.getClass().getName(), e);
        }

        return null;
    }


}
