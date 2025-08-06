package com.aizuda.snailjob.server.common.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author opensnail
 * @date 2023-10-15 16:06:20
 * @since 2.4.0
 */
@Data
@Deprecated
public class JobStatusUpdateRequestVO {

    @NotNull(message = "id cannot be null")
    private Long id;

    @NotNull(message = "jobStatus cannot be null")
    private Integer jobStatus;

}
