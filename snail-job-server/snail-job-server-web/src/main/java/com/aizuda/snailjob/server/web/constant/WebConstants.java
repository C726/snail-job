package com.aizuda.snailjob.server.web.constant;

import com.aizuda.snailjob.common.core.constant.SystemConstants;

import java.io.File;

public interface WebConstants extends SystemConstants {

    String WORKDIR = System.getProperty("user.dir") + File.separator + "sj-python-workspace" + File.separator;

    String DOCKER_FILE = "Dockerfile";

    String DEFAULT_DOCKER_HOST = "unix:///var/run/docker.sock";

    String WINDOWS_DEFAULT_DOCKER_HOST = "npipe:////./pipe/docker_engine";


}
