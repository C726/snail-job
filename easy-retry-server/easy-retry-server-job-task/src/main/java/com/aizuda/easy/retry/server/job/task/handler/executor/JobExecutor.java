package com.aizuda.easy.retry.server.job.task.handler.executor;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.server.job.task.handler.interrupt.InterruptJobContext;

/**
 * @author www.byteblogs.com
 * @date 2023-09-24 11:40:21
 * @since 2.4.0
 */
public interface JobExecutor {

    TaskInstanceTypeEnum getTaskInstanceType();

    void execute(JobExecutorContext context);
}
