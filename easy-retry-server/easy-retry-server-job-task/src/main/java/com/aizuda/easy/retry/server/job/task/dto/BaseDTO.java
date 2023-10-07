package com.aizuda.easy.retry.server.job.task.dto;

import lombok.Data;

/**
 * @author www.byteblogs.com
 * @date 2023-10-06 17:05:04
 * @since 2.4.0
 */
@Data
public class BaseDTO {

    private Long jobId;
    private Long taskId;
    private String groupName;
    private Long taskInstanceId;
    private Integer taskInstanceType;
    private String clientId;
}
