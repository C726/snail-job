package com.aizuda.snailjob.server.web.service;

import com.aizuda.snailjob.server.web.model.response.ContainerVO;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.Frame;

import java.util.List;

public interface DockerService {

    boolean buildImage(String groupName, String path);

    boolean createContainer(String containerName, String imageName);

    List<ContainerVO> getContainerList(String containerName);

    InspectContainerResponse getContainerById(String id);

    ResultCallback<Frame> getContainerLogById(String id) throws InterruptedException;
}
