package com.aizuda.easy.retry.server.job.task.handler.prepare;

import com.aizuda.easy.retry.common.core.enums.JobTaskBatchStatusEnum;
import com.aizuda.easy.retry.server.job.task.BlockStrategy;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;
import com.aizuda.easy.retry.server.job.task.strategy.BlockStrategies;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskInstanceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.ZoneId;

/**
 * 处理处于PROCESSING状态的任务
 *
 * @author www.byteblogs.com
 * @date 2023-10-05 18:29:22
 * @since 2.4.0
 */
@Component
public class ProcessingJobPrepareHandler extends AbstractJobPrePareHandler {

    @Autowired
    private JobTaskInstanceMapper jobTaskInstanceMapper;
    @Override
    public boolean matches(Integer status) {
        return JobTaskBatchStatusEnum.RUNNING.getStatus() == status;
    }

    @Override
    protected void doHandler(JobTaskPrepareDTO prepare) {

        // 计算超时时间
        long delay = prepare.getExecutionAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                - System.currentTimeMillis();

        int blockStrategy = prepare.getBlockStrategy();
        // PROCESSING -> 计算超时时间  到达超时时间直接置为进行中断
        if (delay > prepare.getExecutorTimeout() * 1000) {
            blockStrategy = BlockStrategies.BlockStrategyEnum.OVERLAY.getBlockStrategy();
        }

        BlockStrategies.BlockStrategyContext blockStrategyContext = JobTaskConverter.INSTANCE.toBlockStrategyContext(prepare);
        BlockStrategy blockStrategyInterface = BlockStrategies.BlockStrategyEnum.getBlockStrategy(blockStrategy);
        blockStrategyInterface.block(blockStrategyContext);

    }

}
