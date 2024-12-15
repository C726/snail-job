package com.aizuda.snailjob.server.web.model.request;

import lombok.Data;

@Data
public class CreateContainerRequestVO {

    private String groupName;

    private String namespaceId;

    private String imageName;
}
