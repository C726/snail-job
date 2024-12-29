package com.aizuda.snailjob.server.web.model.request;

import lombok.Data;

@Data
public class BuildImageRequestVO {

    private String groupName;

    private Long publishConfigId;
}
