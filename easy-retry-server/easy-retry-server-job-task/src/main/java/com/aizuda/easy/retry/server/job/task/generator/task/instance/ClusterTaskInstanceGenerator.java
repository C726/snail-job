package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.client.RequestBuilder;
import com.aizuda.easy.retry.server.common.client.RpcClient;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.common.handler.ClientNodeAllocateHandler;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.server.job.task.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGenerator;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGeneratorContext;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 12:59:53
 * @since 2.4.0
 */
@Component
@Slf4j
public class ClusterTaskInstanceGenerator implements JobTaskInstanceGenerator {

    @Autowired
    protected ClientNodeAllocateHandler clientNodeAllocateHandler;
    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.CLUSTER;
    }

    @Override
    public void generate(JobTaskInstanceGenerateContext context) {
        // 生成可执行任务
        RegisterNodeInfo serverNode = clientNodeAllocateHandler.getServerNode(context.getGroupName());
        if (Objects.isNull(serverNode)) {
            log.error("无可执行的客户端信息. jobId:[{}]", context.getJobId());
            return;
        }

        // 新增任务实例
        JobTaskInstance jobTaskInstance = JobTaskConverter.INSTANCE.toJobTaskInstance(context);
        jobTaskInstance.setClientId(serverNode.getHostId());
        Assert.isTrue(1 == jobTaskInstanceMapper.insert(jobTaskInstance), () -> new EasyRetryServerException("新增任务实例失败"));
    }

    @Override
    public void interrupt(InterruptJobContext context) {
        JobTaskInstance jobTaskInstance = jobTaskInstanceMapper.selectOne(
                new LambdaQueryWrapper<JobTaskInstance>().eq(JobTaskInstance::getTaskId, context.getTaskId()));
        Assert.notNull(jobTaskInstance, () -> new EasyRetryServerException("任务实例不存在. [{}]", context.getTaskId()));

        String clientId = jobTaskInstance.getClientId();
        RegisterNodeInfo registerNodeInfo = CacheRegisterTable.getServerNode(context.getGroupName(), clientId);
        RpcClient rpcClient = RequestBuilder.<RpcClient, Result>newBuilder()
                .hostPort(registerNodeInfo.getHostPort())
                .groupName(context.getGroupName())
                .hostId(registerNodeInfo.getHostId())
                .hostIp(registerNodeInfo.getHostIp())
                .contextPath(registerNodeInfo.getContextPath())
                .client(RpcClient.class)
                .build();

        InterruptJobDTO interruptJobDTO = new InterruptJobDTO();
        interruptJobDTO.setTaskId(context.getTaskId());
        interruptJobDTO.setJobId(context.getJobId());
        interruptJobDTO.setGroupName(context.getGroupName());
        Result<Boolean> result = rpcClient.interrupt(interruptJobDTO);

        int taskStatus;
        if (result.getStatus() == StatusEnum.YES.getStatus() && Boolean.TRUE.equals(result.getData())) {
            taskStatus = TaskStatusEnum.INTERRUPT_SUCCESS.getStatus();
            // 重新生成任务
            JobTaskGenerator jobTaskGenerator = SpringContext.getBeanByType(JobTaskGenerator.class);
            JobTaskGeneratorContext jobTaskGeneratorContext = JobTaskConverter.INSTANCE.toJobTaskGeneratorContext(context);
            jobTaskGenerator.generateJobTask(jobTaskGeneratorContext);
        } else {
            taskStatus = TaskStatusEnum.INTERRUPT_FAIL.getStatus();
        }

        jobTaskInstance.setExecuteStatus(taskStatus);
        Assert.isTrue(1 == jobTaskInstanceMapper.updateById(jobTaskInstance),
                () -> new EasyRetryServerException("更新任务实例失败. taskId:[{}] taskInstance:[{}]", jobTaskInstance.getTaskId(), jobTaskInstance.getId()));

        JobTaskMapper jobTaskMapper = SpringContext.getBeanByType(JobTaskMapper.class);
        JobTask jobTask = new JobTask();
        jobTask.setTaskStatus(taskStatus);
        jobTask.setId(interruptJobDTO.getTaskId());
        Assert.isTrue(1 == jobTaskMapper.updateById(jobTask), () -> new EasyRetryServerException("更新调度任务失败. jopId:[{}]", context.getJobId()));

    }

}
