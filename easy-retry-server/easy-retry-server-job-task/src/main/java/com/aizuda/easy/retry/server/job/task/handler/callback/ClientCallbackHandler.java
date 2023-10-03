package com.aizuda.easy.retry.server.job.task.handler.callback;

import com.aizuda.easy.retry.client.model.request.DispatchJobResultRequest;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;

/**
 * @author www.byteblogs.com
 * @date 2023-10-03 23:10:50
 * @since 2.4.0
 */
public interface ClientCallbackHandler {

    TaskInstanceTypeEnum getTaskInstanceType();

    void callback(ClientCallbackContext context);
}
