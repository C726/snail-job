package com.aizuda.easy.retry.server.job.task.scan;

import akka.actor.AbstractActor;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.cache.CacheRegisterTable;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.common.handler.ClientNodeAllocateHandler;
import com.aizuda.easy.retry.server.job.task.BlockStrategy;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobTimerTaskDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGenerator;
import com.aizuda.easy.retry.server.job.task.strategy.BlockStrategies;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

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
    private JobMapper jobMapper;
    @Autowired
    private JobTaskMapper jobTaskMapper;
    @Autowired
    protected ClientNodeAllocateHandler clientNodeAllocateHandler;
    @Autowired
    private JobTaskGenerator jobTaskGenerator;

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
        if (Objects.isNull(jobTask)) {
            jobTaskGenerator.generateJobTask(JobTaskConverter.INSTANCE.toJobTaskGeneratorContext(prepare));
        } else {
            if (!JobTimerWheelHandler.isExisted(prepare.getGroupName(), prepare.getJobId())) {
                RegisterNodeInfo serverNode = clientNodeAllocateHandler.getServerNode(prepare.getGroupName());
                if (Objects.isNull(serverNode)) {
                    log.error("无可执行的客户端信息. jobId:[{}]", prepare.getJobId());
                    return;
                }

                // 进入时间轮
                long delay = prepare.getNextTriggerAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        - System.currentTimeMillis();
                JobTimerTaskDTO jobTimerTaskDTO = new JobTimerTaskDTO();
                jobTimerTaskDTO.setTaskId(jobTask.getId());
                jobTimerTaskDTO.setGroupName(jobTask.getGroupName());
                jobTimerTaskDTO.setJobId(jobTask.getJobId());

                JobTimerWheelHandler.register(prepare.getGroupName(), prepare.getJobId(),
                        new JobTimerTask(jobTimerTaskDTO), delay, TimeUnit.MILLISECONDS);
                return;
            }

            BlockStrategies.BlockStrategyContext blockStrategyContext = JobTaskConverter.INSTANCE.toBlockStrategyContext(jobTask);
            BlockStrategy blockStrategy = BlockStrategies.BlockStrategyEnum.getBlockStrategy(
                prepare.getBlockStrategy());
            blockStrategyContext.setTaskInstanceType(prepare.getTaskInstanceType());
            blockStrategy.block(blockStrategyContext);
        }


    }
}
