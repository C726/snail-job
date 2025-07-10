package com.aizuda.snailjob.client.starter;


import com.aizuda.snailjob.client.common.properties.SnailJobProperties;
import com.aizuda.snailjob.client.core.Report;
import com.aizuda.snailjob.client.core.Scanner;
import com.aizuda.snailjob.client.core.annotation.Retryable;
import com.aizuda.snailjob.client.core.callback.complete.RetryCompleteCallback;
import com.aizuda.snailjob.client.core.callback.complete.SimpleRetryCompleteCallback;
import com.aizuda.snailjob.client.core.client.SnailRetryEndPoint;
import com.aizuda.snailjob.client.core.executor.RemoteCallbackExecutor;
import com.aizuda.snailjob.client.core.executor.RemoteRetryExecutor;
import com.aizuda.snailjob.client.core.intercepter.SnailRetryPointcutAdvisor;
import com.aizuda.snailjob.client.core.log.RetryLogReport;
import com.aizuda.snailjob.client.core.register.RetryableRegistrar;
import com.aizuda.snailjob.client.core.report.AsyncReport;
import com.aizuda.snailjob.client.core.report.SyncReport;
import com.aizuda.snailjob.client.core.strategy.LocalRetryStrategies;
import com.aizuda.snailjob.client.core.strategy.ManualRetryStrategies;
import com.aizuda.snailjob.client.core.strategy.RemoteRetryStrategies;
import com.aizuda.snailjob.client.core.strategy.RetryStrategy;
import com.aizuda.snailjob.client.starter.intercepter.SnailRetryInterceptor;
import java.util.List;
import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Role;
import org.springframework.core.Ordered;
import org.springframework.core.env.StandardEnvironment;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(Retryable.class)
@ConditionalOnProperty(prefix = "snail-job", name = "enabled", havingValue = "true")
public class SnailJobClientRetryCoreAutoConfiguration {

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public Advisor snailJobPointcutAdvisor(MethodInterceptor snailJobInterceptor) {
        return new SnailRetryPointcutAdvisor(snailJobInterceptor);
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public MethodInterceptor snailJobInterceptor(StandardEnvironment standardEnvironment,
        @Lazy RetryStrategy localRetryStrategies) {
        Integer order = standardEnvironment
            .getProperty(SnailJobClientsRegistrar.AOP_ORDER_CONFIG, Integer.class,
                Ordered.HIGHEST_PRECEDENCE);

        return new SnailRetryInterceptor(order, localRetryStrategies);
    }

    @Bean
    RetryCompleteCallback retryCompleteCallback() {
        return new SimpleRetryCompleteCallback();
    }

    @Bean
    RemoteCallbackExecutor remoteCallbackExecutor() {
        return new RemoteCallbackExecutor();
    }

    @Bean
    RetryableRegistrar retryableRegistrar(List<Scanner> scanners) {
        return new RetryableRegistrar(scanners);
    }

    @Bean
    RetryLogReport retryLogReport(SnailJobProperties snailJobProperties) {
        return new RetryLogReport(snailJobProperties);
    }

    @Bean
    RemoteRetryExecutor remoteRetryExecutor(RetryStrategy retryStrategy) {
        return new RemoteRetryExecutor(retryStrategy);
    }

    @Bean
    SnailRetryEndPoint snailRetryEndPoint(RemoteRetryExecutor remoteRetryExecutor,
        RemoteCallbackExecutor remoteCallbackExecutor, SnailJobProperties snailJobProperties) {
        return new SnailRetryEndPoint(remoteRetryExecutor, remoteCallbackExecutor,
            snailJobProperties);
    }

    @Bean
    AsyncReport asyncReport(SnailJobProperties snailJobProperties) {
        return new AsyncReport(snailJobProperties);
    }

    @Bean
    SyncReport syncReport(SnailJobProperties snailJobProperties){
     return  new SyncReport(snailJobProperties);
    }

    @Bean
    LocalRetryStrategies  localRetryStrategies(List<Report> reports, SnailJobProperties snailJobProperties){
     return  new LocalRetryStrategies(reports, snailJobProperties);
    }

    @Bean
    RemoteRetryStrategies remoteRetryStrategies(List<Report> reports, SnailJobProperties snailJobProperties){
     return  new RemoteRetryStrategies(reports, snailJobProperties);
    }

    @Bean
    ManualRetryStrategies manualRetryStrategies(List<Report> reports, SnailJobProperties snailJobProperties){
     return  new ManualRetryStrategies(reports, snailJobProperties);
    }

}
