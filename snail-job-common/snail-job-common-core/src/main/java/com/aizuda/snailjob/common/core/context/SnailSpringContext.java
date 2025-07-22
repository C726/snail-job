package com.aizuda.snailjob.common.core.context;

import java.util.HashMap;
import java.util.Map;
import lombok.Setter;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;

/**
 * 完全独立于任何框架的上下文工具类
 */
public final class SnailSpringContext {

    private SnailSpringContext() {}

    // 上下文提供者接口
    public interface ContextProvider {
        <T> T getBean(String name);
        <T> T getBean(Class<T> requiredType);
        <T> T getBean(String name, Class<T> requiredType);
        ApplicationContext getContext() throws Exception;
        void publishEvent(ApplicationEvent applicationEvent);
        void publishEvent(Object event);
    }

    // 注册的上下文提供者
    private static final Map<String, ContextProvider> providers = new HashMap<>();
    // 当前激活的提供者名称
    private static String activeProvider;
    // 日志接口（可选）
    @Setter
    private static Logger logger = new DefaultLogger();

    // 日志接口
    public interface Logger {
        void error(String message, Object... args);
    }

    // 默认日志实现（可替换）
    private static class DefaultLogger implements Logger {
        @Override
        public void error(String message, Object... args) {
            System.err.printf("[ERROR] " + message + "%n", args);
        }
    }

    /**
     * 注册上下文提供者
     * @param name 提供者名称（如 "spring", "solon"）
     * @param provider 提供者实现
     */
    public static void registerProvider(String name, ContextProvider provider) {
        providers.put(name, provider);
        if (activeProvider == null) {
            activeProvider = name;
        }
    }

    /**
     * 设置当前激活的提供者
     * @param name 提供者名称
     */
    public static void setActiveProvider(String name) {
        if (!providers.containsKey(name)) {
            throw new IllegalArgumentException("No provider registered with name: " + name);
        }
        activeProvider = name;
    }



    private static ContextProvider getActiveProvider() {
        if (activeProvider == null || !providers.containsKey(activeProvider)) {
            throw new IllegalStateException("No active context provider registered. " +
                "Please register a provider using SnailContext.registerProvider()");
        }
        return providers.get(activeProvider);
    }

    // ========== 公共静态方法 ==========

    public static <T> T getBeanByType(Class<T> clazz) {
        return getBean(clazz);
    }

    public static <T> T getBean(String name) {
        try {
            return getActiveProvider().getBean(name);
        } catch (Exception exception) {
            logger.error("BeanName:{} not exist，Exception => {}", name, exception.getMessage());
            return null;
        }
    }

    public static <T> T getBean(Class<T> requiredType) {
        try {
            return getActiveProvider().getBean(requiredType);
        } catch (Exception exception) {
            logger.error("BeanType:{} not exist，Exception => {}", requiredType.getName(), exception.getMessage());
            return null;
        }
    }

    public static <T> T getBean(String name, Class<T> requiredType) {
        try {
            return getActiveProvider().getBean(name, requiredType);
        } catch (Exception exception) {
            logger.error("BeanName:{} not exist，Exception => {}", name, exception.getMessage());
            return null;
        }
    }

    public static ApplicationContext getContext() {
        try {
            return getActiveProvider().getContext();
        } catch (Exception exception) {
            logger.error("BeanName:{} not exist，Exception => {}",  exception.getMessage());
            return null;
        }
    }
    public static void  publishEvent(ApplicationEvent applicationEvent) {
        try {
             getActiveProvider().publishEvent(applicationEvent);
        } catch (Exception exception) {
            logger.error("BeanName:{} not exist，Exception => {}",  exception.getMessage());
        }
    }
    public static void  publishEvent(Object event) {
        try {
            getActiveProvider().publishEvent(event);
        } catch (Exception exception) {
            logger.error("BeanName:{} not exist，Exception => {}",  exception.getMessage());
        }
    }
}