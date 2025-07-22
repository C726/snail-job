package com.aizuda.snailjob.client.solon.plugin.config;

import com.aizuda.snailjob.client.common.properties.SnailJobProperties;
import com.aizuda.snailjob.client.core.Report;
import com.aizuda.snailjob.client.core.Scanner;
import com.aizuda.snailjob.client.core.callback.complete.RetryCompleteCallback;
import com.aizuda.snailjob.client.core.callback.complete.SimpleRetryCompleteCallback;
import com.aizuda.snailjob.client.core.client.SnailRetryEndPoint;
import com.aizuda.snailjob.client.core.executor.RemoteCallbackExecutor;
import com.aizuda.snailjob.client.core.executor.RemoteRetryExecutor;
import com.aizuda.snailjob.client.core.log.RetryLogReport;
import com.aizuda.snailjob.client.core.register.RetryableRegistrar;
import com.aizuda.snailjob.client.core.report.AsyncReport;
import com.aizuda.snailjob.client.core.report.SyncReport;
import com.aizuda.snailjob.client.core.strategy.LocalRetryStrategies;

import com.aizuda.snailjob.client.core.strategy.ManualRetryStrategies;
import com.aizuda.snailjob.client.core.strategy.RemoteRetryStrategies;
import com.aizuda.snailjob.client.core.strategy.RetryStrategy;
import java.util.List;
import org.noear.solon.annotation.Bean;
import org.noear.solon.annotation.Configuration;


/**
 * @author zc
 */

@Configuration
public class SnailJobClientRetryCoreAutoConfiguration {

    @Bean
   public  RetryStrategy localRetryStrategies(List<Report> reports,
        SnailJobProperties snailJobProperties) {
        return new LocalRetryStrategies(reports, snailJobProperties);
    }
    @Bean
    public RetryStrategy manualRetryStrategies(List<Report> reports,
        SnailJobProperties snailJobProperties) {
        return new ManualRetryStrategies(reports, snailJobProperties);
    }
    @Bean
    public RetryStrategy remoteRetryStrategies(List<Report> reports,
        SnailJobProperties snailJobProperties) {
        return new RemoteRetryStrategies(reports, snailJobProperties);
    }




    @Bean
    public  SimpleRetryCompleteCallback retryCompleteCallback() {
        return new SimpleRetryCompleteCallback();
    }

    @Bean
    public RemoteCallbackExecutor remoteCallbackExecutor() {
        return new RemoteCallbackExecutor();
    }

    @Bean
    public RetryableRegistrar retryableRegistrar(List<Scanner> scanners) {
        return new RetryableRegistrar(scanners);
    }

    @Bean
    public RetryLogReport retryLogReport(SnailJobProperties snailJobProperties) {
        return new RetryLogReport(snailJobProperties);
    }

    @Bean
    public RemoteRetryExecutor remoteRetryExecutor(RetryStrategy retryStrategy) {
        return new RemoteRetryExecutor(retryStrategy);
    }

    @Bean
    public SnailRetryEndPoint snailRetryEndPoint(RemoteRetryExecutor remoteRetryExecutor,
        RemoteCallbackExecutor remoteCallbackExecutor, SnailJobProperties snailJobProperties) {
        return new SnailRetryEndPoint(remoteRetryExecutor, remoteCallbackExecutor,
            snailJobProperties);
    }

    @Bean
    public AsyncReport asyncReport(SnailJobProperties snailJobProperties) {
        return new AsyncReport(snailJobProperties);
    }

    @Bean
    public SyncReport syncReport(SnailJobProperties snailJobProperties) {
        return new SyncReport(snailJobProperties);
    }



}
