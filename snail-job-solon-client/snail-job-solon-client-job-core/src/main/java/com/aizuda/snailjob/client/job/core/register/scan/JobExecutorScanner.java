package com.aizuda.snailjob.client.job.core.register.scan;

import com.aizuda.snailjob.client.common.util.ReflectionUtils;
import com.aizuda.snailjob.client.job.core.IJobExecutor;
import com.aizuda.snailjob.client.job.core.Scanner;
import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.annotation.MapExecutor;
import com.aizuda.snailjob.client.job.core.annotation.MergeReduceExecutor;
import com.aizuda.snailjob.client.job.core.annotation.ReduceExecutor;
import com.aizuda.snailjob.client.job.core.cache.JobExecutorInfoCache;
import com.aizuda.snailjob.client.job.core.dto.JobArgs;
import com.aizuda.snailjob.client.job.core.dto.JobExecutorInfo;
import com.aizuda.snailjob.client.job.core.dto.MapArgs;
import com.aizuda.snailjob.client.job.core.dto.MergeReduceArgs;
import com.aizuda.snailjob.client.job.core.dto.ReduceArgs;
import com.aizuda.snailjob.client.job.core.dto.ShardingJobArgs;
import com.aizuda.snailjob.common.log.SnailJobLog;
import com.google.common.collect.Lists;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.Solon;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.BeanWrap;
import org.noear.solon.core.util.ClassUtil;
import org.noear.solon.core.util.ReflectUtil;

/**
 * @author: opensnail
 * @date : 2023-09-27 16:55
 */
@Component
@Slf4j
public class JobExecutorScanner implements Scanner {


    @Override
    public List<JobExecutorInfo> doScan() {
        return scanJobExecutor();
    }

    private List<JobExecutorInfo> scanJobExecutor() {
        List<JobExecutorInfo> jobExecutorInfoList = new ArrayList<>();

        // 获取所有 Bean 包装
        Collection<BeanWrap> beanWraps = Solon.context().getWrapsOfType(Object.class);
        for (BeanWrap beanWrap : beanWraps) {
            Object bean = beanWrap.raw();
            Class<?> beanType = beanWrap.clz();

            Map<Method, JobExecutor> annotatedMethods = new LinkedHashMap<>();
            try {
                // 扫描方法上的 JobExecutor 注解
                for (Method method : ReflectUtil.getMethods(beanType)) {
                    JobExecutor jobExecutor = method.getAnnotation(JobExecutor.class);
                    if (jobExecutor != null) {
                        annotatedMethods.put(method, jobExecutor);
                    }
                }
            } catch (Throwable ex) {
                SnailJobLog.LOCAL.error("JobExecutor load exception for {}: {}", beanType.getName(),
                    ex);
            }

            // 获取原始类（非代理类）
            Class<?> executorNotProxy = ClassUtil.getTypeClass(bean.getClass());
            String executorClassName = executorNotProxy.getName();

            // 通过实现接口进行注册
            if (IJobExecutor.class.isAssignableFrom(beanType)) {
                if (!JobExecutorInfoCache.isExisted(executorClassName)) {
                    Method executeMethod = ReflectionUtils.findMethod(beanType, "jobExecute",
                        JobArgs.class);
                    if (executeMethod == null) {
                        executeMethod = ReflectionUtils.findMethod(beanType, "jobExecute");
                    }

                    if (executeMethod != null) {
                        jobExecutorInfoList.add(new JobExecutorInfo(
                            executorClassName,
                            executeMethod,
                            null, null, null,
                            bean
                        ));
                    }
                }
            }

            // 扫描类上的 JobExecutor 注解
            JobExecutor jobExecutor = beanType.getAnnotation(JobExecutor.class);
            if (jobExecutor != null) {
                String executorName = jobExecutor.name();
                if (!JobExecutorInfoCache.isExisted(executorName)) {
                    // 查找执行方法
                    Method method = null;
                    List<Class<? extends JobArgs>> classes = Lists.newArrayList(
                        ShardingJobArgs.class, JobArgs.class);

                    for (Class<? extends JobArgs> clazz : classes) {
                        method = ReflectionUtils.findMethod(beanType, jobExecutor.method(), clazz);
                        if (method != null) {
                            break;
                        }
                    }

                    if (method == null) {
                        method = ReflectionUtils.findMethod(beanType, jobExecutor.method());
                    }

                    // 扫描其他注解：MapExecutor、ReduceExecutor、MergeReduceExecutor
                    Map<String, Method> mapExecutorMethodMap = new HashMap<>();
                    Method reduceExecutor = null;
                    Method mergeReduceExecutor = null;

                    for (Method m : ReflectUtil.getMethods(beanType)) {
                        Class<?>[] paramTypes = m.getParameterTypes();
                        if (paramTypes.length == 0) {
                            continue;
                        }

                        // 处理 MapExecutor
                        MapExecutor mapAnno = m.getAnnotation(MapExecutor.class);
                        if (mapAnno != null && paramTypes[0].isAssignableFrom(MapArgs.class)) {
                            mapExecutorMethodMap.put(mapAnno.taskName(), m);
                        }

                        // 处理 ReduceExecutor
                        ReduceExecutor reduceAnno = m.getAnnotation(ReduceExecutor.class);
                        if (reduceAnno != null && paramTypes[0].isAssignableFrom(
                            ReduceArgs.class)) {
                            reduceExecutor = m;
                        }

                        // 处理 MergeReduceExecutor
                        MergeReduceExecutor mergeAnno = m.getAnnotation(MergeReduceExecutor.class);
                        if (mergeAnno != null && paramTypes[0].isAssignableFrom(
                            MergeReduceArgs.class)) {
                            mergeReduceExecutor = m;
                        }
                    }

                    if (method != null) {
                        JobExecutorInfo jobExecutorInfo = new JobExecutorInfo(
                            executorName,
                            method,
                            mapExecutorMethodMap,
                            reduceExecutor,
                            mergeReduceExecutor,
                            bean
                        );
                        jobExecutorInfoList.add(jobExecutorInfo);
                    }
                }
            }

            // 处理方法上的注解
            for (Map.Entry<Method, JobExecutor> entry : annotatedMethods.entrySet()) {
                Method executeMethod = entry.getKey();
                JobExecutor methodAnno = entry.getValue();

                if (JobExecutorInfoCache.isExisted(methodAnno.name())) {
                    continue;
                }

                JobExecutorInfo jobExecutorInfo = new JobExecutorInfo(
                    methodAnno.name(),
                    executeMethod,
                    null, null, null,
                    bean
                );
                jobExecutorInfoList.add(jobExecutorInfo);
            }
        }

        return jobExecutorInfoList;
    }
}