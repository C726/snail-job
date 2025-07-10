package com.aizuda.snailjob.client.starter.adapter;

import com.aizuda.snailjob.common.core.context.SnailSpringContext;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEvent;
import org.springframework.stereotype.Component;

/**
 * 适配器 适配spring 传递上下文
 *
 */
@Component
public class SpringContextAdapter implements ApplicationContextAware {

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        // 注册Spring提供者
        SnailSpringContext.registerProvider("spring", new SnailSpringContext.ContextProvider() {
            @Override
            public <T> T getBean(String name) {
                return (T) applicationContext.getBean(name);
            }

            @Override
            public <T> T getBean(Class<T> requiredType) {
                return applicationContext.getBean(requiredType);
            }

            @Override
            public <T> T getBean(String name, Class<T> requiredType) {
                return applicationContext.getBean(name, requiredType);
            }

            @Override
            public ApplicationContext getContext() {
                return applicationContext;
            }

            @Override
            public void publishEvent(ApplicationEvent applicationEvent) {
                applicationContext.publishEvent(applicationEvent);
            }

            @Override
            public void publishEvent(Object event) {
                applicationContext.publishEvent(event);
            }


        });
        
        // 设置Spring为默认提供者
        SnailSpringContext.setActiveProvider("spring");
    }
}