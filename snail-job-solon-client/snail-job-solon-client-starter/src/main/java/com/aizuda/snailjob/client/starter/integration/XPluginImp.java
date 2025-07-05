package com.aizuda.snailjob.client.starter.integration;


import org.noear.solon.Solon;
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
            context.beanScan("com.aizuda.snailjob.common.log");
            context.beanScan("com.aizuda.snailjob.common.core");
            context.beanScan("com.aizuda.snailjob.client.job.core");
            context.beanScan("com.aizuda.snailjob.client.common");
        }
    }
}