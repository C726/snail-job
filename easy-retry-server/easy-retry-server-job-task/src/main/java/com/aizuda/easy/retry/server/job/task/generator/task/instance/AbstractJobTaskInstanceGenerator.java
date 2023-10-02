package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import org.springframework.beans.factory.InitializingBean;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 13:08:14
 * @since 2.4.0
 */
public abstract class AbstractJobTaskInstanceGenerator implements JobTaskInstanceGenerator, InitializingBean {

    @Override
    public void generate(JobTaskInstanceGenerateContext context) {
        doGenerate(context);
    }

    protected abstract void doGenerate(JobTaskInstanceGenerateContext context);

    @Override
    public void afterPropertiesSet() throws Exception {
        JobTaskInstanceGeneratorFactory.registerTaskInstance(getTaskInstanceType(), this);
    }
}
