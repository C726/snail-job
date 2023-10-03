package com.aizuda.easy.retry.server.job.task.handler.callback;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author www.byteblogs.com
 * @date 2023-10-03 23:12:12
 * @since 2.4.0
 */
@Component
@Slf4j
public class ClusterClientCallbackHandler extends AbstractClientCallbackHandler {

    @Autowired
    private JobTaskMapper jobTaskMapper;
    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.CLUSTER;
    }

    @Override
    protected void doCallback(ClientCallbackContext context) {

        JobTask task = new JobTask();
        task.setId(context.getTaskId());
        task.setTaskStatus(context.getTaskStatus());
        jobTaskMapper.updateById(task);

        JobTaskInstance jobTaskInstance = new JobTaskInstance();
        task.setId(context.getTaskInstanceId());
        task.setTaskStatus(context.getTaskStatus());
        jobTaskInstanceMapper.updateById(jobTaskInstance);

    }

}
