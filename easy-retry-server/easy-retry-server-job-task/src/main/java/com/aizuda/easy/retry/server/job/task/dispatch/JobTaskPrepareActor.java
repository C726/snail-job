package com.aizuda.easy.retry.server.job.task.dispatch;

import akka.actor.AbstractActor;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.job.task.handler.prepare.JobPrePareHandler;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 调度任务准备阶段
 *
 * @author www.byteblogs.com
 * @date 2023-09-25 22:20:53
 * @since
 */
@Component(ActorGenerator.JOB_TASK_PREPARE_ACTOR)
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class JobTaskPrepareActor extends AbstractActor {

    @Autowired
    private JobTaskMapper jobTaskMapper;
    @Autowired
    private List<JobPrePareHandler> prePareHandlers;

    @Override
    public Receive createReceive() {
        return receiveBuilder().match(JobTaskPrepareDTO.class, job -> {
            try {
                doPrepare(job);
            } catch (Exception e) {
                log.error("预处理节点异常", e);
            }
        }).build();
    }

    private void doPrepare(JobTaskPrepareDTO prepare) {

        JobTask jobTask = jobTaskMapper.selectOne(new LambdaQueryWrapper<JobTask>()
            .eq(JobTask::getJobId, prepare.getJobId())
            .in(JobTask::getTaskStatus,
                TaskStatusEnum.WAIT.getStatus(), TaskStatusEnum.PROCESSING.getStatus(),
                TaskStatusEnum.INTERRUPTING.getStatus()));

        Integer status = null;
        if (Objects.nonNull(jobTask)) {
            prepare.setExecutionAt(jobTask.getExecutionAt());
            prepare.setTaskId(jobTask.getId());
            status = jobTask.getTaskStatus();
        }

        for (JobPrePareHandler prePareHandler : prePareHandlers) {
            if (prePareHandler.matches(status)) {
                prePareHandler.handler(prepare);
                return;
            }
        }

    }
}
