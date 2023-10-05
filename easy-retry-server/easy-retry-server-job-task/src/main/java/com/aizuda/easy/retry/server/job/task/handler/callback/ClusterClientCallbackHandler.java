package com.aizuda.easy.retry.server.job.task.handler.callback;

import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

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
        Assert.isTrue(1 == jobTaskMapper.updateById(task), ()-> new EasyRetryServerException("更新任务失败"));

        JobTaskInstance jobTaskInstance = new JobTaskInstance();
        jobTaskInstance.setId(context.getTaskInstanceId());
        jobTaskInstance.setExecuteStatus(context.getTaskStatus());
        Assert.isTrue(1 == jobTaskInstanceMapper.updateById(jobTaskInstance), ()-> new EasyRetryServerException("更新任务实例失败"));
    }

}
