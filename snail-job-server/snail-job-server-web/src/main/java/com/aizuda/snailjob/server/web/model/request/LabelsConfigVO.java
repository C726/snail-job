package com.aizuda.snailjob.server.web.model.request;

import lombok.Data;

@Data
public class LabelsConfigVO {
    private String name;
    private Object value;
    private String type;
}
