package com.aizuda.easy.retry.server.job.task;

import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGeneratorContext;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.InterruptJobContext;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGenerateContext;
import com.aizuda.easy.retry.server.job.task.strategy.BlockStrategies;
import com.aizuda.easy.retry.template.datasource.persistence.po.Job;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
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
    JobTaskGeneratorContext toJobTaskGeneratorContext(InterruptJobContext context);
    JobTaskInstanceGenerateContext toJobTaskInstanceGenerateContext(JobTaskGeneratorContext context);

    JobTaskInstance toJobTaskInstance(JobTaskInstanceGenerateContext context);

    @Mappings(
            @Mapping(source = "id", target = "taskId")
    )
    BlockStrategies.BlockStrategyContext toBlockStrategyContext(JobTask jobTask);

    InterruptJobContext toInterruptJobContext(BlockStrategies.BlockStrategyContext context);
}
