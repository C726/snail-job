package com.aizuda.easy.retry.server.job.task.strategy;

import cn.hutool.core.lang.Assert;
import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import com.aizuda.easy.retry.common.core.enums.StatusEnum;
import com.aizuda.easy.retry.common.core.model.Result;
import com.aizuda.easy.retry.server.common.client.RequestBuilder;
import com.aizuda.easy.retry.server.common.client.RpcClient;
import com.aizuda.easy.retry.server.common.dto.RegisterNodeInfo;
import com.aizuda.easy.retry.server.common.exception.EasyRetryServerException;
import com.aizuda.easy.retry.server.job.task.BlockStrategy;
import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobTimerTaskDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskStatusEnum;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGenerator;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGeneratorContext;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.InterruptJobContext;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGenerator;
import com.aizuda.easy.retry.server.job.task.generator.task.instance.JobTaskInstanceGeneratorFactory;
import com.aizuda.easy.retry.server.job.task.scan.JobTimerTask;
import com.aizuda.easy.retry.server.job.task.scan.JobTimerWheelHandler;
import com.aizuda.easy.retry.template.datasource.persistence.mapper.JobTaskMapper;
import com.aizuda.easy.retry.template.datasource.persistence.po.JobTask;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-25 17:52
 */
@Slf4j
public class BlockStrategies {

    @AllArgsConstructor
    @Getter
    public enum BlockStrategyEnum {
        DISCARD(1, new DiscardBlockStrategy()),
        OVERLAY(2, new OverlayBlockStrategy()),
        CONCURRENCY(3, new ConcurrencyBlockStrategy());

        private final int blockStrategy;
        private final BlockStrategy strategy;

        public static BlockStrategy getBlockStrategy(int blockStrategy) {
            for (final BlockStrategyEnum value : BlockStrategyEnum.values()) {
                if (value.blockStrategy == blockStrategy) {
                    return value.getStrategy();
                }
            }

            throw new EasyRetryServerException("不符合的阻塞策略. blockStrategy:[{}]", blockStrategy);
        }

    }

    @Data
    public static class BlockStrategyContext {

        private Long jobId;

        private Long taskId;

        private String groupName;

        /**
         * 任务类型
         */
        private Integer taskInstanceType;

    }

    private static final class DiscardBlockStrategy implements BlockStrategy {

        @Override
        public void block(final BlockStrategyContext context) {
            log.warn("阻塞策略为丢弃此次执行. jobId:[{}]", context.getJobId());
        }
    }

    private static final class OverlayBlockStrategy implements BlockStrategy {

        @Override
        public void block(final BlockStrategyContext context) {
            log.warn("阻塞策略为覆盖. jobId:[{}]", context.getJobId());
            JobTaskInstanceGenerator taskInstance = JobTaskInstanceGeneratorFactory.getTaskInstance(context.taskInstanceType);
            taskInstance.interrupt(JobTaskConverter.INSTANCE.toInterruptJobContext(context));

        }
    }

    private static final class ConcurrencyBlockStrategy implements BlockStrategy {

        @Override
        public void block(final BlockStrategyContext context) {
            log.warn("阻塞策略为并行执行. jobId:[{}]", context.getJobId());

            // 重新生成任务
            JobTaskGenerator jobTaskGenerator = SpringContext.getBeanByType(JobTaskGenerator.class);
            JobTaskGeneratorContext jobTaskGeneratorContext = JobTaskConverter.INSTANCE.toJobTaskGeneratorContext(context);
            jobTaskGenerator.generateJobTask(jobTaskGeneratorContext);
        }
    }


}
