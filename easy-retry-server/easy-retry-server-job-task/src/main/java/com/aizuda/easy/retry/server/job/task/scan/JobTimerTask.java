package com.aizuda.easy.retry.server.job.task.scan;

import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.dto.JobTimerTaskDTO;
import com.aizuda.easy.retry.server.job.task.dto.TaskExecuteDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskStatusEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import io.netty.util.Timeout;
import io.netty.util.TimerTask;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-25 17:28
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

        // 先清除时间轮的缓存
        JobTimerWheelHandler.clearCache(jobTimerTaskDTO.getGroupName(), jobTimerTaskDTO.getJobId());

        JobTaskMapper jobTaskMapper = SpringContext.getBeanByType(JobTaskMapper.class);
        JobTask jobTask = new JobTask();
        jobTask.setId(jobTimerTaskDTO.getTaskId());
        jobTask.setTaskStatus(TaskStatusEnum.PROCESSING.getStatus());
        Assert.isTrue(1 == jobTaskMapper.updateById(jobTask), () -> new EasyRetryServerException("更新任务失败"));

        TaskExecuteDTO taskExecuteDTO = new TaskExecuteDTO();
        taskExecuteDTO.setTaskId(jobTimerTaskDTO.getTaskId());
        taskExecuteDTO.setGroupName(jobTimerTaskDTO.getGroupName());
        ActorRef actorRef = ActorGenerator.jobTaskExecutorActor();
        actorRef.tell(taskExecuteDTO, actorRef);
    }
}
