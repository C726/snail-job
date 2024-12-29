package com.aizuda.snailjob.server.web.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import com.aizuda.snailjob.common.core.util.JsonUtil;
import com.aizuda.snailjob.common.core.util.StreamUtils;
import com.aizuda.snailjob.server.common.exception.SnailJobServerException;
import com.aizuda.snailjob.server.common.util.DateUtils;
import com.aizuda.snailjob.server.web.constant.WebConstants;
import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.base.SjBuildImageResultCallback;
import com.aizuda.snailjob.server.web.model.request.BuildImageRequestVO;
import com.aizuda.snailjob.server.web.model.request.ContainerQueryVO;
import com.aizuda.snailjob.server.web.model.request.CreateContainerRequestVO;
import com.aizuda.snailjob.server.web.model.request.ImageQueryVO;
import com.aizuda.snailjob.server.web.model.response.ContainerResponseVO;
import com.aizuda.snailjob.server.web.model.response.ImageResponseVO;
import com.aizuda.snailjob.server.web.service.DockerService;
import com.aizuda.snailjob.server.web.service.handler.DockerHandler;
import com.aizuda.snailjob.server.web.util.UserSessionUtils;
import com.aizuda.snailjob.template.datasource.persistence.mapper.PublishConfigMapper;
import com.aizuda.snailjob.template.datasource.persistence.po.PublishConfig;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.async.ResultCallbackTemplate;
import com.github.dockerjava.api.command.*;
import com.github.dockerjava.api.model.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.sun.jna.LastErrorException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.aizuda.snailjob.server.common.util.DateUtils.PURE_DATETIME_MS_PATTERN;

@Service
@RequiredArgsConstructor
public class DockerServiceImpl implements DockerService {
    private final DockerHandler dockerHandler;
    private final PublishConfigMapper publishConfigMapper;
    private static final String workdir = WebConstants.WORKDIR;


    @Override
    public String buildImage(BuildImageRequestVO requestVO) {
        String imageName = String.format("sj_%s_%s", requestVO.getGroupName(), DateUtils.toNowFormat(PURE_DATETIME_MS_PATTERN));
        List<File> dockerfileList = FileUtil.loopFiles(workdir + File.separator + requestVO.getGroupName(), pathname -> pathname.getName().equals(WebConstants.DOCKER_FILE));

        Assert.isFalse(dockerfileList.isEmpty(), () -> new SnailJobServerException("不存在Dockerfile文件"));
        Assert.isTrue(dockerfileList.size() == 1, () -> new SnailJobServerException("存在多个Dockerfile文件"));
        File file = dockerfileList.get(0);
        buildImage(file, imageName);
        return imageName;
    }

    private void buildImage(File file, String imageName) {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        try {
            BuildImageCmd imageCmd = dockerClient
                    .buildImageCmd(file)
                    .withRemove(true)
                    .withTags(Sets.newHashSet(imageName));
            imageCmd.exec(new SjBuildImageResultCallback()).awaitImageId();
        } catch (Exception e) {
            if (e.getCause() instanceof IOException) {
                throw new SnailJobServerException("docker连接失败，请确认Docker状态是否正常");
            }
        }

    }

    @Override
    public boolean createContainer(CreateContainerRequestVO requestVO) {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        String image = String.format("%s:latest", requestVO.getImageName());
        String containerName = String.format("sj-%s", requestVO.getGroupName());

        Map<String, String> labels = Maps.newHashMap();
        labels.put("groupName", requestVO.getGroupName());
        labels.put("namespaceId", UserSessionUtils.currentUserSession().getNamespaceId());


        PublishConfig publishConfig = publishConfigMapper.selectById(requestVO.getPublishConfigId());
        HostConfig cfg = new HostConfig();
        cfg.withMemory(publishConfig.getMemory());
        cfg.withAutoRemove(publishConfig.getAutoRemove() == 1);
        // [{key:value}]
        String env = publishConfig.getEnv();

        List<String> envs = Lists.newArrayList();
        Map<String, String> envMap = JsonUtil.parseHashMap(env);
        envMap.forEach((key, value) -> {
            envs.add(String.format("%s=%s", key, value));
        });

        // [{key:value}]
        String dbLabels = publishConfig.getLabels();
        Map<String, String> map = JsonUtil.parseHashMap(dbLabels);
        labels.putAll(map);

        // Create a container
        CreateContainerResponse container = dockerClient
                .createContainerCmd(image)
                .withName(containerName)
                .withEnv(envs)
                .withExposedPorts()
                .withHealthcheck(new HealthCheck())
                .withHostConfig(cfg)
                .withLabels(labels)
                .exec();

        // Start the container
        dockerClient.startContainerCmd(container.getId()).exec();

        return false;
    }

    @Override
    public PageResult<List<ContainerResponseVO>> getContainerList(ContainerQueryVO containerQueryVO) {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        Map<String, String> labels = Maps.newHashMap();
        labels.put("app-name", "snail-job-python-client");
        ListContainersCmd listContainersCmd = dockerClient.listContainersCmd();

        List<Container> containerList = listContainersCmd
//                .withNameFilter()
                .withLabelFilter(labels)
                .withShowAll(true).exec();

        List<ContainerResponseVO> list = StreamUtils.toList(containerList, container -> {
            ContainerResponseVO containerResponseVO = new ContainerResponseVO();
            containerResponseVO.setId(container.getId());
            containerResponseVO.setImage(container.getImage());
            containerResponseVO.setName(container.getNames()[0]);
            containerResponseVO.setStatus(container.getStatus());
            containerResponseVO.setState(container.getState());
            List<ContainerResponseVO.ContainerPortVO> portVOS = StreamUtils.toList(Arrays.stream(container.getPorts()).toList(), new Function<ContainerPort, ContainerResponseVO.ContainerPortVO>() {

                @Override
                public ContainerResponseVO.ContainerPortVO apply(ContainerPort containerPort) {
                    ContainerResponseVO.ContainerPortVO portVO = new ContainerResponseVO.ContainerPortVO();
                    portVO.setPublicPort(containerPort.getPublicPort());
                    portVO.setPrivatePort(containerPort.getPrivatePort());
                    portVO.setIp(containerPort.getIp());
                    portVO.setType(containerPort.getType());
                    return portVO;
                }
            });

            containerResponseVO.setPorts(portVOS);
            return containerResponseVO;
        });

        PageResult<List<ContainerResponseVO>> pageResult = new PageResult<>();
        pageResult.setPage(1);
        pageResult.setSize(10);
        pageResult.setTotal(list.size());
        pageResult.setData(list);
        return pageResult;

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

    @Override
    public boolean quickPublish(CreateContainerRequestVO requestVO) {
        BuildImageRequestVO buildImageRequestVO = new BuildImageRequestVO();
        buildImageRequestVO.setGroupName(requestVO.getGroupName());
        buildImageRequestVO.setPublishConfigId(requestVO.getPublishConfigId());

        requestVO.setImageName(buildImage(buildImageRequestVO));
        createContainer(requestVO);
        return false;
    }

    @Override
    public PageResult<List<ImageResponseVO>> getImageList(ImageQueryVO imageQueryVO) {

        DockerClient dockerClient = dockerHandler.getDockerClient();
        ListImagesCmd listImagesCmd = dockerClient.listImagesCmd();
        List<Image> images = listImagesCmd
                // todo 过滤
//                .withLabelFilter()
                .withShowAll(false)
                .exec();


        List<Container> containerList = dockerClient.listContainersCmd().withShowAll(true).exec();
        List<ImageResponseVO> imageResponseList = images.stream().map(image -> {
            ImageResponseVO imageResponseVO = new ImageResponseVO();
            imageResponseVO.setId(image.getId());
            imageResponseVO.setRepoTags(image.getRepoTags());
            imageResponseVO.setCreated(image.getCreated());
            Map<String, String> labels = image.getLabels();
            if (labels != null) {
                imageResponseVO.setGroupName(labels.get("group-name"));
            }
            imageResponseVO.setUsed(containerList.stream().anyMatch(container -> container.getId().equals(image.getId())));
            return imageResponseVO;
        }).toList();

        PageResult<List<ImageResponseVO>> pageResult = new PageResult<>();
        pageResult.setPage(1);
        pageResult.setSize(10);
        pageResult.setTotal(images.size());
        pageResult.setData(imageResponseList);

        return pageResult;
    }

    @Override
    public boolean dockerStatus() {
        try {
            DockerClient dockerClient = dockerHandler.getDockerClient();
            dockerClient.pingCmd().exec();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Set<String> getNetworkList() {
        DockerClient dockerClient = dockerHandler.getDockerClient();
        List<Network> exec = dockerClient.listNetworksCmd().exec();
        return exec.stream().map(Network::getName).collect(Collectors.toSet());
    }
}
