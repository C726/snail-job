package com.aizuda.easy.retry.server.job.task.handler.interrupt;

import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.client.RequestBuilder;
import com.aizuda.easy.retry.server.common.client.RpcClient;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.common.handler.ClientNodeAllocateHandler;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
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

import java.util.Collections;
import java.util.Objects;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 12:59:53
 * @since 2.4.0
 */
@Component
@Slf4j
public class ClusterTaskInstanceInterrupt extends AbstractJobTaskInstanceInterrupt {

    @Autowired
    protected ClientNodeAllocateHandler clientNodeAllocateHandler;
    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.CLUSTER;
    }

    @Override
    public void doInterrupt(InterruptJobContext context) {
        JobTaskInstance jobTaskInstance = jobTaskInstanceMapper.selectOne(
                new LambdaQueryWrapper<JobTaskInstance>().eq(JobTaskInstance::getTaskId, context.getTaskId()));
        Assert.notNull(jobTaskInstance, () -> new EasyRetryServerException("任务实例不存在. [{}]", context.getTaskId()));

        String clientId = jobTaskInstance.getClientId();
        RegisterNodeInfo registerNodeInfo = CacheRegisterTable.getServerNode(context.getGroupName(), clientId);

        int taskStatus;
        String message;
        if (Objects.nonNull(registerNodeInfo)) {
            Result<Boolean> result = requestClient(context, registerNodeInfo);
            if (result.getStatus() == StatusEnum.YES.getStatus() && Boolean.TRUE.equals(result.getData())) {
                taskStatus = TaskStatusEnum.INTERRUPT_SUCCESS.getStatus();
                message = "任务中断成功";
                // 重新生成任务
                JobTaskGenerator jobTaskGenerator = SpringContext.getBeanByType(JobTaskGenerator.class);
                JobTaskGeneratorContext jobTaskGeneratorContext = JobTaskConverter.INSTANCE.toJobTaskGeneratorContext(context);
                jobTaskGenerator.generateJobTask(jobTaskGeneratorContext);
            } else {
                taskStatus = TaskStatusEnum.INTERRUPT_FAIL.getStatus();
                message = "任务中断失败.";
            }
        } else {
            taskStatus = TaskStatusEnum.PROCESSED_FAIL.getStatus();
            message = "中断任务失败.原因: 无可执行的客户端";
        }

        ActorRef actorRef = ActorGenerator.jobTaskExecutorResultActor();
        JobExecutorResultDTO jobExecutorResultDTO = new JobExecutorResultDTO();
        jobExecutorResultDTO.setTaskInstanceIds(Collections.singletonList(jobTaskInstance.getId()));
        jobExecutorResultDTO.setJobId(jobTaskInstance.getJobId());
        jobExecutorResultDTO.setTaskId(jobTaskInstance.getTaskId());
        jobExecutorResultDTO.setTaskStatus(taskStatus);
        jobExecutorResultDTO.setGroupName(context.getGroupName());
        jobExecutorResultDTO.setClientId(clientId);
        jobExecutorResultDTO.setMessage(message);
        actorRef.tell(jobExecutorResultDTO, actorRef);

    }

    private Result<Boolean> requestClient(InterruptJobContext context, RegisterNodeInfo registerNodeInfo) {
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
        return result;
    }

}
