package com.aizuda.snailjob.client.solon.plugin.scan;

import com.aizuda.snailjob.client.common.annotation.Mapping;
import com.aizuda.snailjob.client.common.annotation.SnailEndPoint;
import com.aizuda.snailjob.client.common.rpc.supports.scan.EndPointInfo;
import com.aizuda.snailjob.common.log.SnailJobLog;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.AppContext;
import org.noear.solon.core.BeanWrap;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @author opensnail
 * @date 2024-04-11 22:29:07
 * @since 3.3.0
 */
@Component
public class SnailEndPointScanner {

    private final AppContext context;

    public SnailEndPointScanner(AppContext context) {
        this.context = context;
    }

    public List<EndPointInfo> doScan() {
        return scanEndPoint();
    }

    private List<EndPointInfo> scanEndPoint() {
        List<EndPointInfo> endPointInfoList = new ArrayList<>();

        // 正确方式：获取所有带有 @SnailEndPoint 注解的 Bean
        for (BeanWrap beanWrap : context.getWrapsOfType(Object.class)) {
            // 获取原始类（非代理类）
            Class<?> clazz = beanWrap.clz();

            // 检查类是否有 @SnailEndPoint 注解
            SnailEndPoint endPointAnnotation = clazz.getAnnotation(SnailEndPoint.class);
            if (endPointAnnotation == null) {
                continue;
            }

            Object bean = beanWrap.get();
            String executorClassName = clazz.getName();

            // 扫描类的方法
            for (Method method : clazz.getDeclaredMethods()) {
                try {
                    // 检查方法是否有 @Mapping 注解
                    Mapping mapping = method.getAnnotation(Mapping.class);
                    if (mapping == null) {
                        continue;
                    }
                    endPointInfoList.add(EndPointInfo.builder()
                        .executorName(executorClassName)
                        .method(method)
                        .executor(bean)
                        .path(mapping.path())
                        .requestMethod(mapping.method())
                        .build());
                } catch (Throwable ex) {
                    SnailJobLog.LOCAL.error("Mapping load exception for {}.{}: {}",
                        executorClassName, method.getName(), ex);
                }
            }
        }

        return endPointInfoList;
    }
}