package com.aizuda.easy.retry.server.job.task.scan;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.common.core.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobExecutorResultDTO;
import com.aizuda.easy.retry.server.job.task.dto.JobLogDTO;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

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

            transactionTemplate.execute(new TransactionCallbackWithoutResult() {
                @Override
                protected void doInTransactionWithoutResult(TransactionStatus status) {
                    JobTask task = new JobTask();
                    task.setId(result.getTaskId());
                    task.setTaskStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
                    Assert.isTrue(1 == jobTaskMapper.updateById(task), ()-> new EasyRetryServerException("更新任务失败"));

                    JobTaskInstance jobTaskInstance = new JobTaskInstance();
                    jobTaskInstance.setId(result.getTaskInstanceId());
                    jobTaskInstance.setExecuteStatus(TaskStatusEnum.PROCESSED_FAIL.getStatus());
                    Assert.isTrue(1 == jobTaskInstanceMapper.updateById(jobTaskInstance), ()-> new EasyRetryServerException("更新任务实例失败"));
                }
            });

            JobLogDTO jobLogDTO = JobTaskConverter.INSTANCE.toJobLogDTO(result);
            jobLogDTO.setMessage(result.getMessage());
            jobLogDTO.setClientId(result.getClientId());
            ActorRef actorRef = ActorGenerator.jobLogActor();
            actorRef.tell(jobLogDTO, actorRef);

        }).build();
    }
}
