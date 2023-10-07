package com.aizuda.easy.retry.server.job.task.handler.executor;

import akka.actor.ActorRef;
import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.server.common.akka.ActorGenerator;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.RealJobExecutorDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobMapper;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author www.byteblogs.com
 * @date 2023-10-03 22:12:40
 * @since 2.4.0
 */
@Slf4j
@Component
public class ClusterJobExecutor extends AbstractJobExecutor {

    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;
    @Autowired
    private JobMapper jobMapper;

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.CLUSTER;
    }

    @Override
    protected void doExecute(JobExecutorContext context) {
        // 调度客户端
        JobTaskInstance jobTaskInstance = jobTaskInstanceMapper.selectOne(
                new LambdaQueryWrapper<JobTaskInstance>().eq(JobTaskInstance::getTaskId, context.getTaskId()));
        Assert.notNull(jobTaskInstance, () -> new EasyRetryServerException("jobTaskInstance is not null. taskId:[{}]", context.getTaskId()));
        Job job = jobMapper.selectById(context.getJobId());

        RealJobExecutorDTO realJobExecutor = JobTaskConverter.INSTANCE.toRealJobExecutorDTO(job, jobTaskInstance);
        ActorRef actorRef = ActorGenerator.jobRealTaskExecutorActor();
        actorRef.tell(realJobExecutor, actorRef);

    }

}
