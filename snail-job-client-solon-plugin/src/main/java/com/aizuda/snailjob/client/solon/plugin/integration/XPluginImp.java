package com.aizuda.snailjob.client.solon.plugin.integration;



import com.aizuda.snailjob.client.core.annotation.Retryable;
import com.aizuda.snailjob.client.core.strategy.LocalRetryStrategies;
import com.aizuda.snailjob.client.core.strategy.RetryStrategy;
import com.aizuda.snailjob.client.solon.plugin.adapter.SolonContextInitializer;
import com.aizuda.snailjob.client.solon.plugin.config.SnailJobClientJobCoreAutoConfiguration;
import com.aizuda.snailjob.client.solon.plugin.config.SnailJobClientRetryCoreAutoConfiguration;
import com.aizuda.snailjob.client.solon.plugin.config.SnailServerInfoServiceImpl;
import com.aizuda.snailjob.client.solon.plugin.intercepter.SnailRetryHeaderAspect;
import com.aizuda.snailjob.client.solon.plugin.intercepter.SnailRetryInterceptor;
import com.aizuda.snailjob.client.solon.plugin.utils.SolonUtils;
import org.noear.solon.Solon;
import org.noear.solon.annotation.Controller;
import org.noear.solon.core.AppContext;
import org.noear.solon.core.Plugin;


/**
 * Snail Job 客户端注册器 - Solon 版本
 *
 * @author: opensnail
 * @date : 2022-03-04 18:44
 */
public class XPluginImp implements Plugin {

    @Override
    public void start(AppContext context) {
        if (Solon.cfg().getBool("snail-job.enable", false)) {
            SolonContextInitializer.init();
            context.beanScan("com.aizuda.snailjob.client.solon.plugin");
            context.beanScan(SnailJobClientJobCoreAutoConfiguration.class);
            context.beanInterceptorAdd(Controller.class, new SnailRetryHeaderAspect());
            context.beanInterceptorAdd(
                Retryable.class, new SnailRetryInterceptor());
            context.beanScan(SnailJobClientRetryCoreAutoConfiguration.class);

        }
    }
}