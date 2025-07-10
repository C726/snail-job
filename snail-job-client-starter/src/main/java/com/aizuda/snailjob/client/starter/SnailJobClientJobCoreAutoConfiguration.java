package com.aizuda.snailjob.client.starter;

import com.aizuda.snailjob.client.common.client.SnailJobCommonEndPoint;
import com.aizuda.snailjob.client.common.handler.ClientRegister;
import com.aizuda.snailjob.client.common.handler.SyncRemoteConfig;
import com.aizuda.snailjob.client.common.properties.SnailJobProperties;
import com.aizuda.snailjob.client.common.properties.SnailServerInfoService;
import com.aizuda.snailjob.client.common.rpc.client.grpc.SnailJobGrpcClient;
import com.aizuda.snailjob.client.common.rpc.server.SnailGrpcServer;
import com.aizuda.snailjob.client.common.rpc.supports.handler.SnailDispatcherRequestHandler;
import com.aizuda.snailjob.client.job.core.Scanner;
import com.aizuda.snailjob.client.job.core.annotation.JobExecutor;
import com.aizuda.snailjob.client.job.core.cache.ThreadPoolCache;
import com.aizuda.snailjob.client.job.core.client.JobEndPoint;
import com.aizuda.snailjob.client.job.core.executor.AnnotationJobExecutor;
import com.aizuda.snailjob.client.job.core.executor.AnnotationMapJobExecutor;
import com.aizuda.snailjob.client.job.core.executor.AnnotationMapReduceJobExecutor;
import com.aizuda.snailjob.client.job.core.executor.builtin.SnailJobHttpExecutor;
import com.aizuda.snailjob.client.job.core.executor.builtin.SnailJobPowerShellJobExecutor;
import com.aizuda.snailjob.client.job.core.executor.builtin.SnailJobShellJobExecutor;
import com.aizuda.snailjob.client.job.core.log.JobLogReport;
import com.aizuda.snailjob.client.job.core.register.JobExecutorRegistrar;
import com.aizuda.snailjob.client.starter.service.SnailServerInfoServiceImpl;
import java.util.List;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ComponentScan({"com.aizuda.snailjob.client.starter.*"})
@ConditionalOnClass(JobExecutor.class)
@ConditionalOnProperty(prefix = "snail-job", name = "enabled", havingValue = "true")
public class SnailJobClientJobCoreAutoConfiguration {

    @Bean
    @ConfigurationProperties(prefix = "snail-job")
    public SnailJobProperties snailJobProperties() {
        return new SnailJobProperties();
    }

    @Bean
    public SnailServerInfoService snailServerInfoService(SnailJobProperties snailJobProperties) {
        return new SnailServerInfoServiceImpl(snailJobProperties);
    }

    @Bean
    SnailJobCommonEndPoint snailJobCommonEndPoint() {
        return new SnailJobCommonEndPoint();
    }

    @Bean
    public ClientRegister clientRegister(SnailJobProperties snailJobProperties) {
        return new ClientRegister(snailJobProperties);
    }

    @Bean
    public SyncRemoteConfig syncRemoteConfig() {
        return new SyncRemoteConfig();
    }

    @Bean
    public JobLogReport jobLogReport(SnailJobProperties snailJobProperties) {
        JobLogReport report = new JobLogReport(snailJobProperties);
        // 添加到日志工廠
        report.addLogReportFactory(report);
        return report;
    }

    @Bean
    public SnailJobGrpcClient snailJobGrpcClient(SnailJobProperties snailJobProperties) {
        return new SnailJobGrpcClient(snailJobProperties);
    }

    @Bean
    public SnailGrpcServer snailGrpcServer(SnailJobProperties snailJobProperties) {
        return new SnailGrpcServer(snailJobProperties,
            new SnailDispatcherRequestHandler(snailJobProperties));
    }

    @Bean
    public ThreadPoolCache threadPoolCache() {
        return new ThreadPoolCache();
    }

    @Bean
    public JobEndPoint jobEndPoint() {
        return new JobEndPoint();
    }

    @Bean
    public SnailJobHttpExecutor snailJobHttpExecutor(SnailJobProperties snailJobProperties) {
        return new SnailJobHttpExecutor(snailJobProperties);
    }

//    @Bean
//    public SnailJobCMDJobExecutor snailJobCMDJobExecutor() {
//        return snailJobCMDJobExecutor();
//    }

    @Bean
    public SnailJobPowerShellJobExecutor snailJobPowerShellJobExecutor() {
        return new SnailJobPowerShellJobExecutor();
    }

    @Bean
    public SnailJobShellJobExecutor snailJobShellJobExecutor() {
        return new SnailJobShellJobExecutor();
    }

    @Bean
    public AnnotationJobExecutor annotationJobExecutor() {
        return new AnnotationJobExecutor();
    }

    @Bean
    public AnnotationMapJobExecutor annotationMapJobExecutor() {
        return new AnnotationMapJobExecutor();
    }

    @Bean
    public AnnotationMapReduceJobExecutor annotationMapReduceJobExecutor() {
        return new AnnotationMapReduceJobExecutor();
    }

    @Bean
    public JobExecutorRegistrar jobExecutorRegistrar(List<Scanner> scanners) {
        return new JobExecutorRegistrar(scanners);
    }


}
