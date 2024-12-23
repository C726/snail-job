package com.aizuda.snailjob.server.web.service.handler;

import com.aizuda.snailjob.server.web.constant.WebConstants;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.okhttp.OkDockerHttpClient;
import org.apache.commons.lang3.SystemUtils;
import org.springframework.stereotype.Component;

@Component
public class DockerHandler {

    public DockerClient getDockerClient() {

        DefaultDockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                .withDockerTlsVerify(false)
                // todo ip换成服务器ip
                .withDockerHost(SystemUtils.IS_OS_WINDOWS ? WebConstants.WINDOWS_DEFAULT_DOCKER_HOST : WebConstants.DEFAULT_DOCKER_HOST)
                .withRegistryUrl("https://index.docker.io/v2/")
                .build();

        OkDockerHttpClient build = new OkDockerHttpClient.Builder()
                .dockerHost(config.getDockerHost())
                .sslConfig(config.getSSLConfig())
                .connectTimeout(30 * 100)
                .build();

        // Create Docker client
        return DockerClientBuilder
                .getInstance(config)
                .withDockerHttpClient(build)
                .build();

    }
}
