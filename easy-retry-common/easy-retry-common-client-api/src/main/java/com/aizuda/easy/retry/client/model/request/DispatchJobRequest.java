package com.aizuda.easy.retry.client.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-26 15:10
 */
@Data
public class DispatchJobRequest {

    @NotNull(message = "jobId 不能为空")
    private Long jobId;

    @NotNull(message = "taskId 不能为空")
    private Long taskId;

    @NotNull(message = "taskInstanceId 不能为空")
    private Long taskInstanceId;

    @NotNull(message = "taskInstanceType 不能为空")
    private Integer taskInstanceType;

    @NotBlank(message = "group 不能为空")
    private String groupName;

    @NotBlank(message = "parallelNum 不能为空")
    private Integer parallelNum;

    @NotNull(message = "executorType 不能为空")
    private Integer executorType;

    @NotBlank(message = "executorName 不能为空")
    private String executorName;

    private Integer shardingTotal;

    private Integer shardingIndex;

}
