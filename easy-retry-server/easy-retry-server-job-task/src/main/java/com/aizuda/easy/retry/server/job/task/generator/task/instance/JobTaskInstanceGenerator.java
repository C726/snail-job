package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.server.job.task.handler.interrupt.InterruptJobContext;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 10:43:58
 * @since 2.4.0
 */
public interface JobTaskInstanceGenerator {

    TaskInstanceTypeEnum getTaskInstanceType();

    void generate(JobTaskInstanceGenerateContext context);

}
