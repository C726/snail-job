package com.aizuda.snailjob.server.web.model.request;

import lombok.Data;

@Data
public class EnvConfigVO {
    private String name;
    private Object value;
    private String type;
}
