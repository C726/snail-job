package com.aizuda.snailjob.client.solon.plugin.config;

import com.aizuda.snailjob.client.common.client.SnailJobCommonEndPoint;
import com.aizuda.snailjob.client.common.handler.ClientRegister;
import com.aizuda.snailjob.client.common.handler.SyncRemoteConfig;
import com.aizuda.snailjob.client.common.config.SnailJobProperties;
import com.aizuda.snailjob.client.common.config.SnailServerInfoService;
import com.aizuda.snailjob.client.common.rpc.client.grpc.SnailJobGrpcClient;
import com.aizuda.snailjob.client.common.rpc.server.SnailGrpcServer;
import com.aizuda.snailjob.client.common.rpc.supports.handler.SnailDispatcherRequestHandler;
import com.aizuda.snailjob.client.job.core.Scanner;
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
import com.aizuda.snailjob.common.core.network.SnailJobNetworkProperties;
import com.aizuda.snailjob.common.core.util.SnailJobNetworkUtils;
import java.util.List;
import org.noear.solon.annotation.Bean;
import org.noear.solon.annotation.BindProps;
import org.noear.solon.annotation.Configuration;


/**
 * @author zc
 */

@Configuration
public class SnailJobClientJobCoreAutoConfiguration {



    @Bean
    @BindProps(prefix = "snail-job")
    public SnailJobProperties snailJobProperties() {
        return new SnailJobProperties();
    }

    @Bean
    @BindProps(prefix = "snail-job.network")
    SnailJobNetworkProperties snailJobNetworkProperties() {
        return new SnailJobNetworkProperties();
    }

    @Bean
    public SnailJobNetworkUtils snailJobNetworkUtils(SnailJobNetworkProperties snailJobNetworkProperties) {
        return new SnailJobNetworkUtils(snailJobNetworkProperties);
    }

    @Bean
    public  SnailServerInfoService snailServerInfoService() {
        return new SnailServerInfoServiceImpl();
    }
    @Bean
    public SnailJobCommonEndPoint snailJobCommonEndPoint() {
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
