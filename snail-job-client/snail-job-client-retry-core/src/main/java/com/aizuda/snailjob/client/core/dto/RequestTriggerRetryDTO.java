package com.aizuda.snailjob.client.core.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class RequestTriggerRetryDTO {
    @NotNull(message = "id cannot be null")
    private Long id;
}
