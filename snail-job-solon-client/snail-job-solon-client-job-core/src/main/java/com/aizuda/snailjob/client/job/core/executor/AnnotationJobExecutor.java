package com.aizuda.snailjob.client.job.core.executor;

import com.aizuda.snailjob.client.common.exception.SnailJobClientException;
import com.aizuda.snailjob.client.common.util.ReflectionUtils;
import com.aizuda.snailjob.client.job.core.cache.JobExecutorInfoCache;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.client.job.core.dto.JobExecutorInfo;
import com.aizuda.snailjob.client.model.ExecuteResult;
import com.aizuda.snailjob.common.core.model.Result;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.noear.solon.annotation.Component;


/**
 * 基于注解的执行器
 *
 * @author opensnail
 * @date 2023-09-27 22:20:36
 * @since 2.4.0
 */
@Component
public class AnnotationJobExecutor extends AbstractJobExecutor {

    @Override
    protected ExecuteResult doJobExecute(final JobArgs jobArgs) {
        JobExecutorInfo jobExecutorInfo = JobExecutorInfoCache.get(jobArgs.getExecutorInfo());
        Class<?>[] paramTypes = jobExecutorInfo.getMethod().getParameterTypes();

        if (paramTypes.length > 0) {
            return safeInvokeMethod(jobExecutorInfo.getMethod(), jobExecutorInfo.getExecutor(), jobArgs);
        } else {
            return safeInvokeMethod(jobExecutorInfo.getMethod(), jobExecutorInfo.getExecutor());
        }
    }
    private ExecuteResult safeInvokeMethod(Method method, Object target, Object... args) {
        try {
            // 确保方法可访问
            ReflectionUtils.makeAccessible(method);

            // 调用方法
            Object result = method.invoke(target, args);
            // 确保返回类型正确
            if (result instanceof ExecuteResult) {
                return (ExecuteResult) result;
            }
            throw new SnailJobClientException("Method return type is not Result");
        } catch (IllegalAccessException | IllegalArgumentException e) {
            throw new SnailJobClientException("Method invocation failed: " + e.getMessage(), e);
        } catch (InvocationTargetException e) {
            Throwable targetEx = e.getTargetException();
            if (targetEx instanceof SnailJobClientException) {
                throw (SnailJobClientException) targetEx;
            }
            throw new SnailJobClientException(
                "Method invocation threw exception: " + targetEx.getMessage(), targetEx);
        }
    }
}
