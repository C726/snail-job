package com.aizuda.snailjob.server.web.service.impl;

import com.aizuda.snailjob.common.core.util.StreamUtils;
import com.aizuda.snailjob.server.common.util.DateUtils;
import com.aizuda.snailjob.server.web.model.base.SjBuildImageResultCallback;
import com.aizuda.snailjob.server.web.model.response.ContainerVO;
import com.aizuda.snailjob.server.web.service.DockerService;
import com.aizuda.snailjob.server.web.service.handler.DockerHandler;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.async.ResultCallbackTemplate;
import com.github.dockerjava.api.command.*;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.ContainerPort;
import com.github.dockerjava.api.model.Frame;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.aizuda.snailjob.server.common.util.DateUtils.PURE_DATETIME_MS_PATTERN;

@Service
@RequiredArgsConstructor
public class DockerServiceImpl implements DockerService {
    private final DockerHandler dockerHandler;

    @Override
    public boolean buildImage(String groupName, String path) {
        String format = String.format("sj_%s_%s", groupName, DateUtils.toNowFormat(PURE_DATETIME_MS_PATTERN));
        DockerClient dockerClient = dockerHandler.getDockerClient();
        BuildImageCmd imageCmd = dockerClient
                .buildImageCmd(new File(path))
                .withTags(Sets.newHashSet(format));
        imageCmd.exec(new SjBuildImageResultCallback()).awaitImageId();

        return false;
    }

    @Override
    public boolean createContainer(String containerName, String imageName) {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        String image = String.format("%s:latest", imageName);
        containerName = String.format("sj_%s_%s", containerName, DateUtils.toNowFormat(PURE_DATETIME_MS_PATTERN));

        // Pull an image
//        try {
//            dockerClient.pullImageCmd(String.format("%s:latest", imageName)).start().awaitCompletion();
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
        Map<String, String> labels = Maps.newHashMap();
        labels.put("name", "snail_job");

        // Create a container
        CreateContainerResponse container = dockerClient
                .createContainerCmd(image)
                .withName(containerName)
                .withLabels(labels)
//                .withCmd("echo", "Hello, Docker-Java!")
                .exec();

        // Start the container
        dockerClient.startContainerCmd(container.getId()).exec();

        return false;
    }

    @Override
    public List<ContainerVO> getContainerList(String containerName) {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        Map<String, String> labels = Maps.newHashMap();
        labels.put("app-name", "snail-job-server");
        ListContainersCmd listContainersCmd = dockerClient.listContainersCmd();

        List<Container> containerList = listContainersCmd.withLabelFilter(labels).withShowAll(true).exec();

        return StreamUtils.toList(containerList, container -> {
            ContainerVO containerVO = new ContainerVO();
            containerVO.setId(container.getId());
            containerVO.setImage(container.getImage());
            containerVO.setName(container.getNames()[0]);
            containerVO.setStatus(container.getStatus());
            containerVO.setState(container.getState());
            List<ContainerVO.ContainerPortVO> portVOS = StreamUtils.toList(Arrays.stream(container.getPorts()).toList(), new Function<ContainerPort, ContainerVO.ContainerPortVO>() {

                @Override
                public ContainerVO.ContainerPortVO apply(ContainerPort containerPort) {
                    ContainerVO.ContainerPortVO portVO = new ContainerVO.ContainerPortVO();
                    portVO.setPublicPort(containerPort.getPublicPort());
                    portVO.setPrivatePort(containerPort.getPrivatePort());
                    portVO.setIp(containerPort.getIp());
                    portVO.setType(containerPort.getType());
                    return portVO;
                }
            });

            containerVO.setPorts(portVOS);
            return containerVO;
        });
    }

    @Override
    public InspectContainerResponse getContainerById(String id) {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        return dockerClient.inspectContainerCmd(id).exec();
    }

    @Override
    public ResultCallback<Frame> getContainerLogById(String id) throws InterruptedException {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        return dockerClient.logContainerCmd(id)
                .withStdErr(true)
                .withStdOut(true)
                .withFollowStream(true)
                .withTailAll()
                .exec(new ResultCallbackTemplate<>() {
            @Override
            public void onNext(Frame object) {
                // ws处理
                System.out.println(object);
            }
        }).awaitStarted();
    }
}
