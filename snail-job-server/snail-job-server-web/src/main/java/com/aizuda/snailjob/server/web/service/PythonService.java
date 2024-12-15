package com.aizuda.snailjob.server.web.service;

import com.aizuda.snailjob.server.web.model.request.RunPythonRequestVO;

public interface PythonService {

    boolean runPython(RunPythonRequestVO pythonPath);

    boolean stopPython();

    Boolean getStatus();

}
