package com.aizuda.snailjob.server.web.model.request;

import lombok.Data;

@Data
public class RunPythonRequestVO {

    private String pythonPath;

    private String command;
}
