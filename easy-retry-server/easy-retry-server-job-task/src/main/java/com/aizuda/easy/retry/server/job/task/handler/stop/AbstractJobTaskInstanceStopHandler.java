package com.aizuda.easy.retry.server.job.task.handler.stop;

import org.springframework.beans.factory.InitializingBean;

/**
 * @author www.byteblogs.com
 * @date 2023-10-03 09:48:10
 * @since 2.4.0
 */
public abstract class AbstractJobTaskInstanceStopHandler implements JobTaskInstanceStopHandler, InitializingBean {

    @Override
    public void interrupt(TaskStopJobContext context) {
        doInterrupt(context);
    }

    protected abstract void doInterrupt(TaskStopJobContext context);

    @Override
    public void afterPropertiesSet() throws Exception {
        JobTaskInstanceStopFactory.registerTaskInstance(getTaskInstanceType(), this);
    }
}
