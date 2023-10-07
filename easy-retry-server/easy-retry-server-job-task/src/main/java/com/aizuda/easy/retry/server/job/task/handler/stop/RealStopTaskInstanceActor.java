package com.aizuda.easy.retry.server.job.task.handler.stop;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import com.aizuda.easy.retry.client.model.StopJobDTO;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.enums.JobTaskBatchStatusEnum;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.client.RequestBuilder;
import com.aizuda.easy.retry.server.common.client.RpcClient;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.dto.RealStopTaskInstanceDTO;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGenerator;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGeneratorContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;

/**
 * @author: www.byteblogs.com
 * @date : 2023-10-07 10:45
 * @since : 2.4.0
 */
@Component(ActorGenerator.REAL_STOP_TASK_INSTANCE_ACTOR)
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class RealStopTaskInstanceActor extends AbstractActor {

    @Override
    public Receive createReceive() {
        return receiveBuilder().match(RealStopTaskInstanceDTO.class, realStopTaskInstanceDTO -> {
            try {
                doStop(realStopTaskInstanceDTO);
            } catch (Exception e) {
              log.error("停止任务执行失败", e);
            }
        }).build();
    }

    private void doStop(final RealStopTaskInstanceDTO realStopTaskInstanceDTO) {

        // 检查客户端是否存在
        RegisterNodeInfo registerNodeInfo = CacheRegisterTable.getServerNode(realStopTaskInstanceDTO.getGroupName(), realStopTaskInstanceDTO.getClientId());
        int taskStatus;
        String message;
        if (Objects.nonNull(registerNodeInfo)) {
            Result<Boolean> result = requestClient(realStopTaskInstanceDTO, registerNodeInfo);
            if (result.getStatus() == StatusEnum.YES.getStatus() && Boolean.TRUE.equals(result.getData())) {
                taskStatus = JobTaskBatchStatusEnum.STOP_SUCCESS.getStatus();
                message = "任务停止成功";
                // 重新生成任务
                JobTaskGenerator jobTaskGenerator = SpringContext.getBeanByType(JobTaskGenerator.class);
                JobTaskGeneratorContext jobTaskGeneratorContext = JobTaskConverter.INSTANCE.toJobTaskGeneratorContext(realStopTaskInstanceDTO);
                jobTaskGenerator.generateJobTask(jobTaskGeneratorContext);
            } else {
                taskStatus = JobTaskBatchStatusEnum.STOP_FAIL.getStatus();
                message = "任务停止失败.";
            }
        } else {
            taskStatus = JobTaskBatchStatusEnum.PROCESSED_FAIL.getStatus();
            message = "任务停止失败.原因: 无可执行的客户端";
        }

        ActorRef actorRef = ActorGenerator.jobTaskExecutorResultActor();
        JobExecutorResultDTO jobExecutorResultDTO = JobTaskConverter.INSTANCE.toJobExecutorResultDTO(realStopTaskInstanceDTO);
        jobExecutorResultDTO.setTaskInstanceIds(Collections.singletonList(realStopTaskInstanceDTO.getTaskInstanceId()));
        jobExecutorResultDTO.setTaskStatus(taskStatus);
        jobExecutorResultDTO.setMessage(message);
        actorRef.tell(jobExecutorResultDTO, actorRef);
    }

    private Result<Boolean> requestClient(RealStopTaskInstanceDTO realStopTaskInstanceDTO, RegisterNodeInfo registerNodeInfo) {
        RpcClient rpcClient = RequestBuilder.<RpcClient, Result>newBuilder()
            .hostPort(registerNodeInfo.getHostPort())
            .groupName(realStopTaskInstanceDTO.getGroupName())
            .hostId(registerNodeInfo.getHostId())
            .hostIp(registerNodeInfo.getHostIp())
            .contextPath(registerNodeInfo.getContextPath())
            .client(RpcClient.class)
            .build();

        StopJobDTO stopJobDTO = new StopJobDTO();
        stopJobDTO.setTaskId(realStopTaskInstanceDTO.getTaskId());
        stopJobDTO.setJobId(realStopTaskInstanceDTO.getJobId());
        stopJobDTO.setGroupName(realStopTaskInstanceDTO.getGroupName());
        return rpcClient.stop(stopJobDTO);
    }
}
