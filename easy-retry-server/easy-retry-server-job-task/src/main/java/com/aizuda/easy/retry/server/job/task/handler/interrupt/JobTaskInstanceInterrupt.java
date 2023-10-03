package com.aizuda.easy.retry.server.job.task.handler.interrupt;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGenerateContext;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 10:43:58
 * @since 2.4.0
 */
public interface JobTaskInstanceInterrupt {

    TaskInstanceTypeEnum getTaskInstanceType();

    void interrupt(InterruptJobContext context);

}
