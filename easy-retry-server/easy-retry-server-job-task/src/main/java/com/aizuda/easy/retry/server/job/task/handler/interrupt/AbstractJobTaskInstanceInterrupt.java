package com.aizuda.easy.retry.server.job.task.handler.interrupt;

import org.springframework.beans.factory.InitializingBean;

/**
 * @author www.byteblogs.com
 * @date 2023-10-03 09:48:10
 * @since 2.4.0
 */
public abstract class AbstractJobTaskInstanceInterrupt implements JobTaskInstanceInterrupt, InitializingBean {

    @Override
    public void interrupt(InterruptJobContext context) {
        doInterrupt(context);
    }

    protected abstract void doInterrupt(InterruptJobContext context);

    @Override
    public void afterPropertiesSet() throws Exception {
        JobTaskInstanceInterruptFactory.registerTaskInstance(getTaskInstanceType(), this);
    }
}
