package com.aizuda.easy.retry.server.job.task.dispatch;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.common.core.enums.JobTaskBatchStatusEnum;
import com.aizuda.easy.retry.common.core.util.JsonUtil;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobLogDTO;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author www.byteblogs.com
 * @date 2023-10-05 17:16:35
 * @since 2.4.0
 */
@Component(ActorGenerator.JOB_EXECUTOR_RESULT_ACTOR)
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@Slf4j
public class JobExecutorResultActor extends AbstractActor {

    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private JobTaskMapper jobTaskMapper;

    @Override
    public Receive createReceive() {
        return receiveBuilder().match(JobExecutorResultDTO.class, result -> {

            List<JobTaskInstance> jobTaskInstances = jobTaskInstanceMapper.selectList(
                new LambdaQueryWrapper<JobTaskInstance>().select(JobTaskInstance::getId, JobTaskInstance::getExecuteStatus)
                .eq(JobTaskInstance::getTaskId, result.getTaskId()));

           boolean existOneProcessingTask = jobTaskInstances.stream().filter(jobTaskInstance -> jobTaskInstance.getExecuteStatus().equals(JobTaskBatchStatusEnum.RUNNING.getStatus())).count() == 1;

            transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                @Override
                protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
                    // TODO  此处存在并发问题????
                    //  如果只有一个为完成的任务，则进行更新
                    if (existOneProcessingTask) {

                        // TODO 此处考虑JobTaskInstance 和 JobTask的状态是否是相同的，因为JobTaskInstance状态是最细粒度的，
                        // 考虑JobTask 状态为 待处理 处理中 全部成功  部分成功 全部失败 部分失败
                        boolean existFailTask = jobTaskInstances.stream()
                            .filter(jobTaskInstance -> Lists.newArrayList(JobTaskBatchStatusEnum.STOP_FAIL.getStatus(), JobTaskBatchStatusEnum.PROCESSED_FAIL.getStatus())
                                .contains(jobTaskInstance.getExecuteStatus())).count() > 0;
                        int status = JobTaskBatchStatusEnum.PROCESSED_SUCCESS.getStatus();
                        if (existFailTask) {
                            status = JobTaskBatchStatusEnum.PROCESSED_FAIL.getStatus();
                        }

                        JobTask task = new JobTask();
                        task.setId(result.getTaskId());
                        task.setTaskStatus(status);
                        Assert.isTrue(1 == jobTaskMapper.updateById(task), ()-> new EasyRetryServerException("更新任务失败"));
                    }

                    JobTaskInstance jobTaskInstance = new JobTaskInstance();
                    jobTaskInstance.setExecuteStatus(result.getTaskStatus());
                    if (Objects.nonNull(result.getResult())) {
                        jobTaskInstance.setResultMessage(JsonUtil.toJsonString(result.getResult()));
                    }

                    Assert.isTrue(1 == jobTaskInstanceMapper.update(jobTaskInstance,
                                    new LambdaUpdateWrapper<JobTaskInstance>().in(JobTaskInstance::getId, result.getTaskInstanceIds())),
                            ()-> new EasyRetryServerException("更新任务实例失败"));



                }
            });

            List<JobTaskInstance> instanceList = jobTaskInstances.stream()
                .filter(jobTaskInstance -> result.getTaskInstanceIds().contains(jobTaskInstance.getId())).collect(
                    Collectors.toList());

            for (JobTaskInstance taskInstance : instanceList) {
                JobLogDTO jobLogDTO = JobTaskConverter.INSTANCE.toJobLogDTO(result);
                jobLogDTO.setMessage(result.getMessage());
                jobLogDTO.setClientId(taskInstance.getClientId());
                jobLogDTO.setTaskInstanceId(taskInstance.getId());
                ActorRef actorRef = ActorGenerator.jobLogActor();
                actorRef.tell(jobLogDTO, actorRef);
            }

        }).build();
    }
}
