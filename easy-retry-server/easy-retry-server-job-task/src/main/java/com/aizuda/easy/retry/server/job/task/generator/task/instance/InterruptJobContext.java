package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 22:53:49
 * @since 2.4.0
 */
@Data
public class InterruptJobContext {

    /**
     * 组名称
     */
    private String groupName;

    /**
     * 任务id
     */
    private Long jobId;

    /**
     * 任务id
     */
    private Long taskId;

    /**
     * 任务类型
     */
    private Integer taskInstanceType;

    /**
     * 下次触发时间
     */
    private LocalDateTime nextTriggerAt;

}
