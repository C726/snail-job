package com.aizuda.snailjob.server.web.controller;

import com.aizuda.snailjob.server.web.annotation.LoginRequired;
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
import java.util.Set;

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
    @LoginRequired
    public PageResult<List<ContainerResponseVO>> getContainerList(ContainerQueryVO containerQueryVO) {
        return dockerService.getContainerList(containerQueryVO);
    }

    @GetMapping("/container/{id}")
    @LoginRequired
    public InspectContainerResponse getContainerById(@PathVariable("id") String id) {
        return dockerService.getContainerById(id);
    }

    @GetMapping("/container/log/{id}")
    @LoginRequired
    public ResultCallback<Frame> getContainerLogById(@PathVariable("id") String id) throws InterruptedException {
        return dockerService.getContainerLogById(id);
    }

    @PostMapping("/create/container")
    @LoginRequired
    public boolean createContainer(@RequestBody CreateContainerRequestVO requestVO) {
        return dockerService.createContainer(requestVO);
    }

    @GetMapping("/image/page/list")
    @LoginRequired
    public PageResult<List<ImageResponseVO>> getImageList(ImageQueryVO imageQueryVO) {
        return dockerService.getImageList(imageQueryVO);
    }

    @PostMapping("/build/image")
    @LoginRequired
    public String buildImage(@RequestBody BuildImageRequestVO requestVO) {
        return dockerService.buildImage(requestVO);
    }

    @PostMapping("/quick/publish")
    @LoginRequired
    public boolean quickPublish(@RequestBody CreateContainerRequestVO requestVO) {
        return dockerService.quickPublish(requestVO);
    }

    @GetMapping("/network/list")
    @LoginRequired
    public Set<String> getNetworkList() {
        return dockerService.getNetworkList();
    }
}
