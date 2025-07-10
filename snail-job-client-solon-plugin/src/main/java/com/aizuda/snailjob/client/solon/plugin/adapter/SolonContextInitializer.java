package com.aizuda.snailjob.client.solon.plugin.adapter;


import com.aizuda.snailjob.common.core.context.SnailSpringContext;
import org.noear.solon.Solon;
import org.noear.solon.core.AppContext;
import org.noear.solon.core.BeanWrap;
import org.noear.solon.core.event.EventBus;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;

public class SolonContextInitializer {

    public static void init() {
        AppContext context = Solon.context();

        // 注册Solon提供者
        SnailSpringContext.registerProvider("solon", new SnailSpringContext.ContextProvider() {
            @Override
            public <T> T getBean(String name) {
                return (T) context.getBean(name);
            }

            @Override
            public <T> T getBean(Class<T> requiredType) {
                return context.getBean(requiredType);
            }

            @Override
            public <T> T getBean(String name, Class<T> requiredType) {
                BeanWrap bw = context.getWrap(name);
                if (bw != null && requiredType.isAssignableFrom(bw.clz())) {
                    return (T) bw.get();
                }
                throw new IllegalArgumentException("Bean not found or type mismatch");
            }

            @Override
            public ApplicationContext getContext() throws Exception {
                throw  new Exception("当前 为solon 框架，无法获取spring 上下文");

            }

            @Override
            public void publishEvent(ApplicationEvent applicationEvent) {
                EventBus.publish(applicationEvent);
            }

            @Override
            public void publishEvent(Object event) {
                EventBus.publish(event);
            }
        });

        // 设置Solon为默认提供者
        SnailSpringContext.setActiveProvider("solon");
    }
}