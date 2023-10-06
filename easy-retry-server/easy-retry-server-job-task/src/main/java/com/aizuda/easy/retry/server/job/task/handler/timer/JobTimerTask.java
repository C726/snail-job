package com.aizuda.easy.retry.server.job.task.handler.timer;

import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.dto.JobTimerTaskDTO;
import com.aizuda.easy.retry.server.job.task.dto.TaskExecuteDTO;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.job.task.handler.timer.JobTimerWheelHandler;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.netty.util.Timeout;
import io.netty.util.TimerTask;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-25 17:28
 * @since 2.4.0
 */
@AllArgsConstructor
@Slf4j
public class JobTimerTask implements TimerTask {

    private JobTimerTaskDTO jobTimerTaskDTO;

    @Override
    public void run(final Timeout timeout) throws Exception {
        // 执行任务调度
        log.info("开始执行任务调度. 当前时间:[{}] groupName:[{}] taskId:[{}]", LocalDateTime.now(),
                jobTimerTaskDTO.getGroupName(), jobTimerTaskDTO.getTaskId());

        try {
            TransactionTemplate transactionTemplate = SpringContext.getBeanByType(TransactionTemplate.class);

            transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                @Override
                protected void doInTransactionWithoutResult(TransactionStatus status) {
                    JobTaskMapper jobTaskMapper = SpringContext.getBeanByType(JobTaskMapper.class);
                    JobTask jobTask = new JobTask();
                    jobTask.setId(jobTimerTaskDTO.getTaskId());
                    jobTask.setExecutionAt(LocalDateTime.now());
                    jobTask.setTaskStatus(TaskStatusEnum.PROCESSING.getStatus());
                    Assert.isTrue(1 == jobTaskMapper.updateById(jobTask), () -> new EasyRetryServerException("更新任务失败"));

                    JobTaskInstanceMapper jobTaskInstanceMapper = SpringContext.getBeanByType(JobTaskInstanceMapper.class);
                    JobTaskInstance jobTaskInstance = new JobTaskInstance();
                    jobTaskInstance.setTaskId(jobTimerTaskDTO.getTaskId());
                    jobTaskInstance.setExecuteStatus(TaskStatusEnum.PROCESSING.getStatus());
                    Assert.isTrue(1 == jobTaskInstanceMapper.update(jobTaskInstance,
                                    new LambdaUpdateWrapper<JobTaskInstance>().eq(JobTaskInstance::getTaskId, jobTimerTaskDTO.getTaskId())),
                            () -> new EasyRetryServerException("更新任务实例失败. [{}]", jobTimerTaskDTO.getTaskId()));
                }
            });

            TaskExecuteDTO taskExecuteDTO = new TaskExecuteDTO();
            taskExecuteDTO.setTaskId(jobTimerTaskDTO.getTaskId());
            taskExecuteDTO.setGroupName(jobTimerTaskDTO.getGroupName());
            taskExecuteDTO.setJobId(jobTimerTaskDTO.getJobId());
            ActorRef actorRef = ActorGenerator.jobTaskExecutorActor();
            actorRef.tell(taskExecuteDTO, actorRef);
        } catch (Exception e) {
            log.error("任务调度执行失败", e);
        } finally {
            // 先清除时间轮的缓存
            JobTimerWheelHandler.clearCache(jobTimerTaskDTO.getGroupName(), jobTimerTaskDTO.getJobId());

        }


    }
}
