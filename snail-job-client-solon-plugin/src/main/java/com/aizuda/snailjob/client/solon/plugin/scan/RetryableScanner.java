package com.aizuda.snailjob.client.solon.plugin.scan;


import com.aizuda.snailjob.client.core.IdempotentIdGenerate;
import com.aizuda.snailjob.client.core.RetryCondition;
import com.aizuda.snailjob.client.core.Scanner;
import com.aizuda.snailjob.client.core.annotation.Retryable;
import com.aizuda.snailjob.client.core.callback.complete.RetryCompleteCallback;
import com.aizuda.snailjob.client.core.retryer.RetryType;
import com.aizuda.snailjob.client.core.retryer.RetryerInfo;
import com.aizuda.snailjob.client.core.strategy.ExecutorMethod;
import com.aizuda.snailjob.common.log.SnailJobLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.core.AppContext;
import org.noear.solon.core.BeanWrap;
import org.noear.solon.annotation.Component;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

/**
 * @author: opensnail
 * @date : 2022-03-03 16:55
 */
@Component
@Slf4j
public class RetryableScanner implements Scanner {

    private final AppContext context;

    public RetryableScanner(AppContext context) {
        this.context = context;
    }

    @Override
    public List<RetryerInfo> doScan() {
        return scanRetryAbleMethod();
    }

    private List<RetryerInfo> scanRetryAbleMethod() {

        List<RetryerInfo> retryerInfoList = new ArrayList<>();
        for (BeanWrap beanWrap : context.getWrapsOfType(Object.class)) {
            // 获取原始类（非代理类）
            Class<?> clazz = beanWrap.clz();
            Object bean = beanWrap.get().getClass().getName();
            String executorClassName = clazz.getName();
            for (Method method : clazz.getDeclaredMethods()) {
                try {
                    // 检查方法是否有 @ExecutorMethodRegister 注解
                    Retryable retryable = method.getAnnotation(
                        Retryable.class);
                    if (retryable == null) {
                        continue;
                    }
                    RetryerInfo retryableRegistrarContext = resolvingRetryable(retryable, clazz.getName(),method);
                    retryerInfoList.add(retryableRegistrarContext);
                } catch (Throwable ex) {
                    SnailJobLog.LOCAL.error("Mapping load exception for {}.{}: {}",
                        executorClassName, method.getName(), ex);
                }
            }
        }
        return retryerInfoList;
    }

    private RetryerInfo resolvingRetryable(Retryable retryable, String executor, Method executorMethodName) {

        //异常校验处理
        Class<? extends Throwable>[] include = retryable.include();
        Class<? extends Throwable>[] exclude = retryable.exclude();
        String executorClassName = executor;
        Class<? extends IdempotentIdGenerate> idempotentIdGenerate = retryable.idempotentId();
        String bizNo = retryable.bizNo();
        RetryType retryType = retryable.retryStrategy();
        int localTimes = retryable.localTimes();
        int localInterval = retryable.localInterval();
        Class<? extends ExecutorMethod> retryMethod = retryable.retryMethod();
        boolean throwException = retryable.isThrowException();
        Class<? extends RetryCompleteCallback> retryCompleteCallback = retryable.retryCompleteCallback();
        boolean async = retryable.async();
        long timeout = retryable.timeout();
        TimeUnit unit = retryable.unit();
        Class<? extends RetryCondition> retryIf = retryable.retryIfResult();
        return new RetryerInfo(retryable.scene(),
                executorClassName,
                new HashSet<>(Arrays.asList(include)),
                new HashSet<>(Arrays.asList(exclude)),
                executor,
                executorMethodName,
                retryType,
                localTimes,
                localInterval,
                idempotentIdGenerate,
                bizNo,
                retryMethod,
                throwException,
                retryCompleteCallback,
                async,
                Boolean.FALSE, // 基于注解的上报不允许强制上报
                timeout,
                unit,
                retryIf
        );
    }


}
