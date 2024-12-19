package com.aizuda.snailjob.server.web.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InitProjectVO {
    @NotBlank
    private String projectName;
    @NotBlank
    private String projectUrl;

}
