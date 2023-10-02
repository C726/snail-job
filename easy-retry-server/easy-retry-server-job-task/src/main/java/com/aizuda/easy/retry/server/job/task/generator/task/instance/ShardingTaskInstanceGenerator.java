package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import com.aizuda.easy.retry.client.model.InterruptJobDTO;
import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 21:37:22
 * @since 2.4.0
 */
@Component
@Slf4j
public class ShardingTaskInstanceGenerator implements JobTaskInstanceGenerator {

    @Override
    public TaskInstanceTypeEnum getTaskInstanceType() {
        return TaskInstanceTypeEnum.SHARDING;
    }

    @Override
    public void generate(JobTaskInstanceGenerateContext context) {

    }

    @Override
    public void interrupt(InterruptJobContext context) {

    }

}
