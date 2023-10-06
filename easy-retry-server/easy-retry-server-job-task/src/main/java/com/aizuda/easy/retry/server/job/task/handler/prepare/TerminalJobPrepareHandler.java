package com.aizuda.easy.retry.server.job.task.handler.prepare;

import com.aizuda.easy.retry.server.job.task.JobTaskConverter;
import com.aizuda.easy.retry.server.job.task.dto.JobTaskPrepareDTO;
import com.aizuda.easy.retry.server.job.task.generator.task.JobTaskGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 处理处于PROCESSED_SUCCESS、PROCESSED_FAIL、INTERRUPT_SUCCESS、INTERRUPT_FAIL状态的任务
 *
 * @author www.byteblogs.com
 * @date 2023-10-02 10:16:28
 * @since 2.4.0
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class TerminalJobPrepareHandler extends AbstractJobPrePareHandler {

    @Autowired
    private JobTaskGenerator jobTaskGenerator;

    @Override
    public boolean matches(Integer status) {
        return Objects.isNull(status);
    }

    @Override
    protected void doHandler(JobTaskPrepareDTO jobPrepareDTO) {
        // 生成任务
        jobTaskGenerator.generateJobTask(JobTaskConverter.INSTANCE.toJobTaskGeneratorContext(jobPrepareDTO));
    }
}
