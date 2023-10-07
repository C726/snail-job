package com.aizuda.easy.retry.server.job.task.handler.stop;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 10:43:58
 * @since 2.4.0
 */
public interface JobTaskInstanceStopHandler {

    TaskInstanceTypeEnum getTaskInstanceType();

    void interrupt(TaskStopJobContext context);

}
