package com.aizuda.snailjob.client.starter;

import com.aizuda.snailjob.client.common.client.SnailJobCommonEndPoint;
import com.aizuda.snailjob.client.common.handler.ClientRegister;
import com.aizuda.snailjob.client.common.handler.SyncRemoteConfig;
import com.aizuda.snailjob.client.common.config.SnailJobProperties;
import com.aizuda.snailjob.client.common.config.SnailServerInfoService;
import com.aizuda.snailjob.client.common.rpc.client.grpc.SnailJobGrpcClient;
import com.aizuda.snailjob.client.common.rpc.server.SnailGrpcServer;
import com.aizuda.snailjob.client.common.rpc.supports.handler.SnailDispatcherRequestHandler;
import com.aizuda.snailjob.client.job.core.Scanner;
import cn.hutool.core.util.StrUtil;
import com.aizuda.snailjob.client.common.config.SnailJobProperties;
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
import com.aizuda.snailjob.common.core.network.SnailJobNetworkProperties;
import java.util.List;
import com.aizuda.snailjob.common.core.util.SnailJobNetworkUtils;
import com.aizuda.snailjob.common.log.SnailJobLog;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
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
    @ConfigurationProperties(prefix = "snail-job.network")
    SnailJobNetworkProperties snailJobNetworkProperties() {
        return new SnailJobNetworkProperties();
    }

    @Bean
    public SnailJobNetworkUtils snailJobNetworkUtils(SnailJobNetworkProperties snailJobNetworkProperties) {
        return new SnailJobNetworkUtils(snailJobNetworkProperties);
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
    private static final String SNAIL_JOB_CLIENT_HOST = "snail-job.host";

    @Bean
    public Object configureSnailJobHost(SnailJobNetworkUtils networkUtils, SnailJobProperties snailJobProperties) {
        String host = snailJobProperties.getHost();
        if (StrUtil.isBlank(host)) {
            host = System.getProperty(SNAIL_JOB_CLIENT_HOST);
            if (StrUtil.isNotBlank(host)) {
                snailJobProperties.setHost(host);
            }
        }

        if (StrUtil.isBlank(host)) {
            // 获取首选IP地址
            host = networkUtils.findPreferredHostAddress();
            snailJobProperties.setHost(host);
            System.setProperty(SNAIL_JOB_CLIENT_HOST, host);
        }

        SnailJobLog.LOCAL.info("Snail-Job 客户端IP为: {}" , host);
        return null; // 不需要实际的bean实例，只是触发配置
    }

}
