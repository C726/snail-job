package com.aizuda.easy.retry.server.job.task.dto;

import lombok.Data;

import java.util.List;

/**
 * @author www.byteblogs.com
 * @date 2023-10-05 17:18:38
 * @since 2.4.0
 */
@Data
public class JobExecutorResultDTO {

    private Long jobId;

    private Long taskId;

    private List<Long> taskInstanceIds;

    private String groupName;

    private Integer taskStatus;

    private String message;

    private String clientId;

    private Integer taskInstanceType;

    private Object result;

}
