package com.aizuda.easy.retry.server.job.task.generator.task;

import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobLogDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobTimerTaskDTO;
import com.aizuda.easy.retry.common.core.enums.JobTaskBatchStatusEnum;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGenerateContext;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGenerator;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGeneratorFactory;
import com.aizuda.easy.retry.server.job.task.handler.timer.JobTimerTask;
import com.aizuda.easy.retry.server.job.task.handler.timer.JobTimerWheelHandler;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.ZoneId;
import java.util.concurrent.TimeUnit;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 10:22:26
 * @since 2.4.0
 */
@Component
@Slf4j
public class JobTaskGenerator {

    @Autowired
    private JobTaskMapper jobTaskMapper;

    @Transactional
    public void generateJobTask(JobTaskGeneratorContext context) {

        // 生成一个新的任务
        JobTask jobTask = new JobTask();
        jobTask.setJobId(context.getJobId());
        jobTask.setGroupName(context.getGroupName());

        // 无执行的节点
        if (CollectionUtils.isEmpty(CacheRegisterTable.getServerNodeSet(context.getGroupName()))) {
            jobTask.setTaskStatus(JobTaskBatchStatusEnum.PROCESSED_FAIL.getStatus());
            Assert.isTrue(1 == jobTaskMapper.insert(jobTask), () -> new EasyRetryServerException("新增调度任务失败.jobId:[{}]", context.getJobId()));

            JobLogDTO jobLogDTO = new JobLogDTO();
            jobLogDTO.setJobId(context.getJobId());
            jobLogDTO.setTaskId(jobTask.getId());
            jobLogDTO.setGroupName(context.getGroupName());
            jobLogDTO.setMessage("无可执行的客户节点, 任务实例无法生成");
            ActorRef actorRef = ActorGenerator.jobLogActor();
            actorRef.tell(jobLogDTO, actorRef);
            return;
        }

        // 生成一个新的任务
        jobTask.setTaskStatus(JobTaskBatchStatusEnum.WAITING.getStatus());
        Assert.isTrue(1 == jobTaskMapper.insert(jobTask), () -> new EasyRetryServerException("新增调度任务失败.jobId:[{}]", context.getJobId()));

        // 生成任务实例 集群模式 广播模式 分片模式
        JobTaskInstanceGenerator taskInstance = JobTaskInstanceGeneratorFactory.getTaskInstance(context.getTaskInstanceType());
        JobTaskInstanceGenerateContext instanceGenerateContext = JobTaskConverter.INSTANCE.toJobTaskInstanceGenerateContext(context);
        instanceGenerateContext.setTaskId(jobTask.getId());
        taskInstance.generate(instanceGenerateContext);

        // 进入时间轮
        long delay = context.getNextTriggerAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                - System.currentTimeMillis();
        JobTimerTaskDTO jobTimerTaskDTO = new JobTimerTaskDTO();
        jobTimerTaskDTO.setTaskId(jobTask.getId());
        jobTimerTaskDTO.setGroupName(jobTask.getGroupName());
        jobTimerTaskDTO.setJobId(jobTask.getJobId());

        JobTimerWheelHandler.register(context.getGroupName(), context.getJobId(),
                new JobTimerTask(jobTimerTaskDTO), delay, TimeUnit.MILLISECONDS);
    }

}
