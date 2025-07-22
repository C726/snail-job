package com.aizuda.snailjob.client.solon.plugin.intercepter;


import com.aizuda.snailjob.client.core.intercepter.RetrySiteSnapshot;
import com.aizuda.snailjob.common.core.constant.SystemConstants;
import com.aizuda.snailjob.common.core.model.SnailJobHeaders;
import com.aizuda.snailjob.common.core.util.JsonUtil;
import com.aizuda.snailjob.common.log.SnailJobLog;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Controller;
import org.noear.solon.core.aspect.Interceptor;
import org.noear.solon.core.aspect.Invocation;
import org.noear.solon.core.handle.Context;

/**
 * 服务间调用传递请求头和响应头 solon 适配 todo  需要拦截器注册
 *
 * @author: opensnail
 * @date : 2022-04-18 09:19
 * @since 1.0.0
 */
@Component
@Slf4j
public class SnailRetryHeaderAspect implements Interceptor {


    @Override
    public Object doIntercept(Invocation inv) throws Throwable {
        //定位目标对象
        Controller controller = inv.getTargetAnnotation(Controller.class);
        if (controller == null ) {
            return inv.invoke();
        }
        // 执行前
        if (!before(inv)) {
            return inv.invoke();
        }
        // 异常处理
        Object result;
        try {
            result = inv.invoke();
        } finally {
            afterReturning(inv);
        }
        // 执行完成后
        return result;
    }


    public Boolean before(Invocation inv) throws Throwable {
        if (skip()) {
            return false;
        }
        if (Objects.isNull(Context.current())) {
            return false;
        }
        String xRetry = Context.current().header(SystemConstants.SNAIL_JOB_HEAD_KEY);
        if (Objects.nonNull(xRetry)) {
            // 标记进入方法的时间
            RetrySiteSnapshot.setEntryMethodTime(System.currentTimeMillis());
            SnailJobLog.LOCAL.info("snail retry request header :[{}]", xRetry);
            RetrySiteSnapshot.setRetryHeader(JsonUtil.parseObject(xRetry, SnailJobHeaders.class));
        }
        return true;
    }

//    @Around(value = "@within(org.springframework.web.bind.annotation.RestController)")
//    public Object around(ProceedingJoinPoint point) throws Throwable {
//
//        before();
//
//        Throwable throwable = null;
//        Object result = null;
//        try {
//            result = point.proceed();
//        } catch (Throwable t) {
//            throwable = t;
//        } finally {
//            afterReturning();
//        }
//
//        if (throwable != null) {
//            throw throwable;
//        } else {
//            return result;
//        }
//    }

    public void afterReturning(Invocation inv) throws Throwable {

        if (Objects.isNull(Context.current())) {
            return;
        }
        Context.current().headerAdd(SystemConstants.SNAIL_JOB_STATUS_CODE_KEY,
            RetrySiteSnapshot.getRetryStatusCode());
        if (skip()) {
            return;
        }
        // 服务端重试的在com.aizuda.snailjob.client.core.client.SnailRetryEndPoint.dispatch 中进行清除threadLocal
        if (Objects.nonNull(RetrySiteSnapshot.getStage())
            && RetrySiteSnapshot.EnumStage.REMOTE.getStage() == RetrySiteSnapshot.getStage()) {
            return;
        }
        // 这里清除是为了,非服务端直接触发的节点，需要清除 threadLocal里面的标记
        RetrySiteSnapshot.removeRetryHeader();
        RetrySiteSnapshot.removeRetryStatusCode();
        RetrySiteSnapshot.removeEntryMethodTime();

    }

    /**
     * 本地重试不执行afterReturning和before方法，避免header传递失效
     *
     * @return
     */
    private boolean skip() {

        Integer stage = RetrySiteSnapshot.getStage();
        if (Objects.nonNull(stage)
            && RetrySiteSnapshot.EnumStage.LOCAL.getStage() == RetrySiteSnapshot.getStage()) {
            return true;
        }

        return false;
    }


}
