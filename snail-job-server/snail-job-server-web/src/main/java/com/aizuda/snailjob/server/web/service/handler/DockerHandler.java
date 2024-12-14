package com.aizuda.snailjob.server.web.service.handler;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.okhttp.OkDockerHttpClient;
import org.springframework.stereotype.Component;

@Component
public class DockerHandler {

    public DockerClient getDockerClient() {

        DefaultDockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                .withDockerTlsVerify(false)
                // 这里填最上面填的ip端口号，ip换成服务器ip
                .withDockerHost("unix:///var/run/docker.sock")
                // docker API版本号，可以用docker version查看
//                .withApiVersion("1.41")
                // 默认
//                .withRegistryUrl("https://index.docker.io/v1/")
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
