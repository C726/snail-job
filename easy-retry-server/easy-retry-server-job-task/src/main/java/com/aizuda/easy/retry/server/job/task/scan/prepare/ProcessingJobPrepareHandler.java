package com.aizuda.easy.retry.server.job.task.scan.prepare;

import akka.actor.ActorRef;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.job.task.BlockStrategy;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;
import com.aizuda.easy.retry.server.job.task.strategy.BlockStrategies;
import org.springframework.stereotype.Component;

import java.time.ZoneId;

/**
 * 处理处于PROCESSING状态的任务
 *
 * @author www.byteblogs.com
 * @date 2023-10-05 18:29:22
 * @since 2.4.0
 */
@Component
public class ProcessingJobPrepareHandler extends AbstractJobPrePareHandler {

    @Override
    public boolean matches(Integer status) {
        return TaskStatusEnum.PROCESSING.getStatus() == status;
    }

    @Override
    protected void doHandler(JobTaskPrepareDTO prepare) {
        // 计算超时时间
        long delay = prepare.getExecutionAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                - System.currentTimeMillis();

        // PROCESSING -> 计算超时时间  到达超时时间直接置为失败
        if (delay > prepare.getExecutorTimeout() * 1000) {
            ActorRef actorRef = ActorGenerator.jobTaskExecutorResultActor();
            JobExecutorResultDTO jobExecutorResultDTO = new JobExecutorResultDTO();
            jobExecutorResultDTO.setJobId(prepare.getJobId());
            jobExecutorResultDTO.setTaskId(prepare.getTaskId());
            jobExecutorResultDTO.setGroupName(prepare.getGroupName());
//            jobExecutorResultDTO.setClientId();
            jobExecutorResultDTO.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
            jobExecutorResultDTO.setTaskInstanceId(0L);
            jobExecutorResultDTO.setJobId(prepare.getJobId());

            actorRef.tell(jobExecutorResultDTO, actorRef);
            return;
        }

        // 未超时的执行阻塞策略
        BlockStrategies.BlockStrategyContext blockStrategyContext = JobTaskConverter.INSTANCE.toBlockStrategyContext(jobTask);
        blockStrategyContext.setTaskInstanceType(prepare.getTaskInstanceType());
        blockStrategyContext.setNextTriggerAt(prepare.getNextTriggerAt());
        BlockStrategy blockStrategy = BlockStrategies.BlockStrategyEnum.getBlockStrategy(
                prepare.getBlockStrategy());
        blockStrategy.block(blockStrategyContext);

    }

}
