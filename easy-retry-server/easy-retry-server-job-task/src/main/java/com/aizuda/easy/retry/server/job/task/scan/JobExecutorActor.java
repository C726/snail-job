package com.aizuda.easy.retry.server.job.task.scan;

import akka.actor.AbstractActor;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.common.core.log.LogUtils;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.dto.TaskExecuteDTO;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.job.task.handler.executor.JobExecutor;
import com.aizuda.easy.retry.server.job.task.handler.executor.JobExecutorContext;
import com.aizuda.easy.retry.server.job.task.handler.executor.JobExecutorFactory;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-25 17:41
 * @since : 2.4.0
 */
@Component(ActorGenerator.JOB_EXECUTOR_ACTOR)
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class JobExecutorActor extends AbstractActor {

    @Autowired
    private JobTaskMapper jobTaskMapper;
    @Autowired
    private JobMapper jobMapper;

    @Override
    public Receive createReceive() {
        return receiveBuilder().match(TaskExecuteDTO.class, taskExecute -> {
            try {
                doExecute(taskExecute);
            } catch (Exception e) {
                LogUtils.error(log, "job executor exception. [{}]", taskExecute, e);

                JobTask jobTask = new JobTask();
                jobTask.setId(taskExecute.getTaskId());
                jobTask.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
                Assert.isTrue(1 == jobTaskMapper.updateById(jobTask), () -> new EasyRetryServerException("更新任务失败"));
            }
        }).build();
    }

    private void doExecute(final TaskExecuteDTO taskExecute) {

        Job job = jobMapper.selectById(taskExecute.getJobId());
        JobExecutor jobExecutor = JobExecutorFactory.getJobExecutor(job.getTaskInstanceType());

        JobExecutorContext context = new JobExecutorContext();
        context.setTaskId(taskExecute.getTaskId());
        context.setGroupName(taskExecute.getGroupName());
        context.setJobId(job.getId());
        context.setTaskInstanceType(job.getTaskInstanceType());
        jobExecutor.execute(context);

    }
}
