package com.aizuda.easy.retry.server.job.task.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-26 15:39
 */
@Data
public class TaskExecuteDTO {

    private Long taskId;
    private String groupName;
    private Integer parallelNum;
    private Integer executorType;
    private String executorName;
}
