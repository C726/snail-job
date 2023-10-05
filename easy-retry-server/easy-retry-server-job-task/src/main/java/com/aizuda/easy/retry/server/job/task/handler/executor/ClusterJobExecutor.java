package com.aizuda.easy.retry.server.job.task.handler.executor;

import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.client.model.request.DispatchJobRequest;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.client.RequestBuilder;
import com.aizuda.easy.retry.server.common.client.RpcClient;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobLogDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author www.byteblogs.com
 * @date 2023-10-03 22:12:40
 * @since 2.4.0
 */
@Slf4j
@Component
public class ClusterJobExecutor extends AbstractJobExecutor {

    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;
    @Autowired
    private JobMapper jobMapper;
    @Autowired
    private JobTaskMapper jobTaskMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.CLUSTER;
    }

    @Override
    protected void doExecute(JobExecutorContext context) {
        // 调度客户端
        JobTaskInstance jobTaskInstance = jobTaskInstanceMapper.selectOne(
                new LambdaQueryWrapper<JobTaskInstance>().eq(JobTaskInstance::getTaskId, context.getTaskId()));
        Assert.notNull(jobTaskInstance, () -> new EasyRetryServerException("jobTaskInstance is not null. taskId:[{}]", context.getTaskId()));

        RegisterNodeInfo registerNodeInfo = CacheRegisterTable.getServerNode(jobTaskInstance.getGroupName(), jobTaskInstance.getClientId());

        if (Objects.isNull(registerNodeInfo)) {
            ActorRef actorRef = ActorGenerator.jobTaskExecutorResultActor();
            JobExecutorResultDTO jobExecutorResultDTO = new JobExecutorResultDTO();
            jobExecutorResultDTO.setTaskInstanceId(jobTaskInstance.getId());
            jobExecutorResultDTO.setJobId(jobTaskInstance.getJobId());
            jobExecutorResultDTO.setTaskId(jobTaskInstance.getTaskId());
            jobExecutorResultDTO.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
            jobExecutorResultDTO.setMessage("中断任务失败.原因: 无可执行的客户端");
            actorRef.tell(jobExecutorResultDTO, actorRef);
            return;
        }

        JobLogDTO jobLogDTO = JobTaskConverter.INSTANCE.toJobLogDTO(context);
        RpcClient rpcClient = RequestBuilder.<RpcClient, Result>newBuilder()
                .hostPort(registerNodeInfo.getHostPort())
                .groupName(registerNodeInfo.getGroupName())
                .hostId(registerNodeInfo.getHostId())
                .hostIp(registerNodeInfo.getHostIp())
                .contextPath(registerNodeInfo.getContextPath())
                .client(RpcClient.class)
                .build();

        Job job = jobMapper.selectById(jobTaskInstance.getJobId());
        DispatchJobRequest dispatchJobRequest = new DispatchJobRequest();
        dispatchJobRequest.setJobId(jobTaskInstance.getJobId());
        dispatchJobRequest.setTaskId(jobTaskInstance.getTaskId());
        dispatchJobRequest.setGroupName(jobTaskInstance.getGroupName());
        dispatchJobRequest.setExecutorType(job.getExecutorType());
        dispatchJobRequest.setExecutorName(job.getExecutorName());
        dispatchJobRequest.setParallelNum(job.getParallelNum());
        dispatchJobRequest.setTaskInstanceType(job.getTaskInstanceType());
        dispatchJobRequest.setTaskInstanceId(jobTaskInstance.getId());
        Result<Boolean> dispatch = rpcClient.dispatch(dispatchJobRequest);
        if (dispatch.getStatus() == StatusEnum.YES.getStatus() && Objects.equals(dispatch.getData(), Boolean.TRUE)) {
            jobLogDTO.setMessage("任务调度成功");
        } else {
            jobLogDTO.setMessage("任务调度失败.原因:" + dispatch.getMessage());
        }

        jobLogDTO.setTaskInstanceId(jobTaskInstance.getId());
        jobLogDTO.setClientId(registerNodeInfo.getHostId());
        ActorRef actorRef = ActorGenerator.jobLogActor();
        actorRef.tell(jobLogDTO, actorRef);
    }

}
