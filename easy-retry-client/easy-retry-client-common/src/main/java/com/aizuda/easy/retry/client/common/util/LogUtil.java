package com.aizuda.easy.retry.client.common.util;

import com.aizuda.easy.retry.client.common.dto.JobContext;
import com.aizuda.easy.retry.client.common.dto.LogContentDTO;

import java.util.Objects;

/**
 * @author wodeyangzipingpingwuqi
 * @date 2023-12-27
 * @since 1.0.0
 */
public class LogUtil {

    /**
     * Get log content.
     *
     * @return LogContentDTO
     */
    public static LogContentDTO getLogContent() {

        // Job context
        JobContext context = ThreadLocalUtil.getJobContext();

        // Not job context
        if (Objects.isNull(context)) {
            return null;
        }

        // Cron job.
        LogContentDTO logContentDTO = new LogContentDTO();
        logContentDTO.addJobIdField(context.getJobId());
        logContentDTO.addJobInstanceIdField(context.getTaskBatchId());
        logContentDTO.addCircleIdField(context.getTaskId());
        logContentDTO.addJobInstanceTaskIdField(context.getTaskId());
        logContentDTO.addJobDispatchVersionTaskIdField(context.getTaskBatchId());
        return logContentDTO;
    }
}
