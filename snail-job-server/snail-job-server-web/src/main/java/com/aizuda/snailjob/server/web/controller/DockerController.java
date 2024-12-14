package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.web.model.response.ContainerVO;
import com.aizuda.snailjob.server.web.service.DockerService;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.Frame;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/docker")
@RequiredArgsConstructor
public class DockerController {

    private final DockerService dockerService;

    @GetMapping("/container/list")
    public List<ContainerVO> getContainerList(@RequestParam("containerName") String containerName) {
        return dockerService.getContainerList(containerName);
    }

    @GetMapping("/container/{id}")
    public InspectContainerResponse getContainerById(@PathVariable("id") String id) {
        return dockerService.getContainerById(id);
    }

    @GetMapping("/container/log/{id}")
    public ResultCallback<Frame> getContainerLogById(@PathVariable("id") String id) throws InterruptedException {
        return dockerService.getContainerLogById(id);
    }

    @GetMapping("/create/container")
    public boolean createContainer(@RequestParam("containerName") String containerName, @RequestParam("imageName") String imageName) {
        return dockerService.createContainer(containerName, imageName);
    }

    @GetMapping("/build/image")
    public boolean buildImage(@RequestParam("imagerName") String imagerName, @RequestParam("path") String path) {
        return dockerService.buildImage(imagerName, path);
    }
}
