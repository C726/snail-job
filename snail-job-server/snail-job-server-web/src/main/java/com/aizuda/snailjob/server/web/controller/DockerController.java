package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.BuildImageRequestVO;
import com.aizuda.snailjob.server.web.model.request.ContainerQueryVO;
import com.aizuda.snailjob.server.web.model.request.CreateContainerRequestVO;
import com.aizuda.snailjob.server.web.model.request.ImageQueryVO;
import com.aizuda.snailjob.server.web.model.response.ContainerResponseVO;
import com.aizuda.snailjob.server.web.model.response.ImageResponseVO;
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

    @GetMapping("/status")
    public boolean dockerStatus() {
        return dockerService.dockerStatus();
    }

    @GetMapping("/container/page/list")
    public PageResult<List<ContainerResponseVO>> getContainerList(ContainerQueryVO containerQueryVO) {
        return dockerService.getContainerList(containerQueryVO);
    }

    @GetMapping("/container/{id}")
    public InspectContainerResponse getContainerById(@PathVariable("id") String id) {
        return dockerService.getContainerById(id);
    }

    @GetMapping("/container/log/{id}")
    public ResultCallback<Frame> getContainerLogById(@PathVariable("id") String id) throws InterruptedException {
        return dockerService.getContainerLogById(id);
    }

    @PostMapping("/create/container")
    public boolean createContainer(@RequestBody CreateContainerRequestVO requestVO) {
        return dockerService.createContainer(requestVO);
    }

    @GetMapping("/image/page/list")
    public PageResult<List<ImageResponseVO>> getImageList(ImageQueryVO imageQueryVO) {
        return dockerService.getImageList(imageQueryVO);
    }

    @PostMapping("/build/image")
    public String buildImage(@RequestBody BuildImageRequestVO requestVO) {
        return dockerService.buildImage(requestVO);
    }

    @PostMapping("/quick/publish")
    public boolean quickPublish(@RequestBody CreateContainerRequestVO requestVO) {
        return dockerService.quickPublish(requestVO);
    }
}
