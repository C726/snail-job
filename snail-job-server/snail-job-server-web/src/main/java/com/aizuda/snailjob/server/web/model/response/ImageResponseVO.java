package com.aizuda.snailjob.server.web.model.response;

import lombok.Data;

import java.util.Map;

@Data
public class ImageResponseVO {

    private Long created;
    private String id;
    private String groupName;
    private String[] repoTags;
    private Long size;
    public Map<String, String> labels;
    private boolean isUsed;

}
