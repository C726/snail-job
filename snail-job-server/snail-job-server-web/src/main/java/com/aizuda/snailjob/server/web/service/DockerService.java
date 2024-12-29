package com.aizuda.snailjob.server.web.service;

import com.aizuda.snailjob.server.web.model.base.PageResult;
import com.aizuda.snailjob.server.web.model.request.BuildImageRequestVO;
import com.aizuda.snailjob.server.web.model.request.ContainerQueryVO;
import com.aizuda.snailjob.server.web.model.request.CreateContainerRequestVO;
import com.aizuda.snailjob.server.web.model.request.ImageQueryVO;
import com.aizuda.snailjob.server.web.model.response.ContainerResponseVO;
import com.aizuda.snailjob.server.web.model.response.ImageResponseVO;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.Frame;

import java.util.List;
import java.util.Set;

public interface DockerService {

    String buildImage(BuildImageRequestVO requestVO);

    boolean createContainer(CreateContainerRequestVO requestVO);

    PageResult<List<ContainerResponseVO>> getContainerList(ContainerQueryVO containerQueryVO);

    InspectContainerResponse getContainerById(String id);

    ResultCallback<Frame> getContainerLogById(String id) throws InterruptedException;

    boolean quickPublish(CreateContainerRequestVO requestVO);

    PageResult<List<ImageResponseVO>> getImageList(ImageQueryVO imageQueryVO);

    boolean dockerStatus();

    Set<String> getNetworkList();

}
