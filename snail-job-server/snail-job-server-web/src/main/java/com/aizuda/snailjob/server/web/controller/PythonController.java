package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.web.model.request.RunPythonRequestVO;
import com.aizuda.snailjob.server.web.service.PythonService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/python")
@RequiredArgsConstructor
public class PythonController {
    private final PythonService pythonService;

    @PostMapping("/run")
    public Boolean run(@RequestBody RunPythonRequestVO requestVO) {
        return pythonService.runPython(requestVO);
    }

    @PostMapping("/stop")
    public Boolean stop() {
        return pythonService.stopPython();
    }

    @GetMapping("/status")
    public Boolean getStatus() {
        return pythonService.getStatus();
    }
}
