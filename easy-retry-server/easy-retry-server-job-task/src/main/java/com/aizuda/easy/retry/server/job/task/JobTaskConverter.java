package com.aizuda.easy.retry.server.job.task;

import com.aizuda.easy.retry.client.model.request.DispatchJobRequest;
import com.aizuda.easy.retry.client.model.request.DispatchJobResultRequest;
import com.aizuda.easy.retry.server.job.task.dto.*;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGeneratorContext;
import com.aizuda.easy.retry.server.job.task.handler.callback.ClientCallbackContext;
import com.aizuda.easy.retry.server.job.task.handler.executor.JobExecutorContext;
import com.aizuda.easy.retry.server.job.task.handler.stop.TaskStopJobContext;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGenerateContext;
import com.aizuda.easy.retry.server.job.task.strategy.BlockStrategies;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobLogMessage;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTaskInstance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * @author: www.byteblogs.com
 * @date : 2021-11-26 15:22
 */
@Mapper
public interface JobTaskConverter {

    JobTaskConverter INSTANCE = Mappers.getMapper(JobTaskConverter.class);

    @Mappings(
            @Mapping(source = "id", target = "jobId")
    )
    JobTaskPrepareDTO toJobTaskPrepare(Job job);

    JobTaskGeneratorContext toJobTaskGeneratorContext(JobTaskPrepareDTO jobTaskPrepareDTO);

    JobTaskGeneratorContext toJobTaskGeneratorContext(BlockStrategies.BlockStrategyContext context);

    JobTaskGeneratorContext toJobTaskGeneratorContext(RealStopTaskInstanceDTO context);

    JobTaskInstanceGenerateContext toJobTaskInstanceGenerateContext(JobTaskGeneratorContext context);

    JobTaskInstance toJobTaskInstance(JobTaskInstanceGenerateContext context);

    BlockStrategies.BlockStrategyContext toBlockStrategyContext(JobTaskPrepareDTO prepareDTO);

    TaskStopJobContext toInterruptJobContext(BlockStrategies.BlockStrategyContext context);

    JobLogMessage toJobLogMessage(JobLogDTO jobLogDTO);

    JobLogDTO toJobLogDTO(JobExecutorContext context);

    JobLogDTO toJobLogDTO(JobExecutorResultDTO resultDTO);

    JobLogDTO toJobLogDTO(BaseDTO baseDTO);

    JobLogDTO toJobLogDTO(DispatchJobResultRequest request);

    ClientCallbackContext toClientCallbackContext(DispatchJobResultRequest request);

    DispatchJobRequest toDispatchJobRequest(RealJobExecutorDTO realJobExecutorDTO);

    @Mappings({
            @Mapping(source = "job.groupName", target = "groupName"),
            @Mapping(source = "jobTaskInstance.id", target = "taskInstanceId"),
            @Mapping(source = "jobTaskInstance.argsStr", target = "argsStr"),
            @Mapping(source = "jobTaskInstance.argsType", target = "argsType"),
            @Mapping(source = "jobTaskInstance.extAttrs", target = "extAttrs")
    })
    RealJobExecutorDTO toRealJobExecutorDTO(Job job, JobTaskInstance jobTaskInstance);

    JobExecutorResultDTO toJobExecutorResultDTO(ClientCallbackContext context);

    JobExecutorResultDTO toJobExecutorResultDTO(RealStopTaskInstanceDTO realStopTaskInstanceDTO);

    RealStopTaskInstanceDTO toRealStopTaskInstanceDTO(TaskStopJobContext context);

}
