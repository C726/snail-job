package com.aizuda.easy.retry.client.model.request;

import com.aizuda.easy.retry.client.model.ExecuteResult;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-26 15:10
 */
@Data
public class DispatchJobResultRequest {

    private Long jobId;

    private Long taskId;

    private Long taskInstanceId;

    /**
     * 任务类型
     */
    private Integer taskInstanceType;

    private String groupName;

    private Integer taskStatus;

    private ExecuteResult executeResult;

}
