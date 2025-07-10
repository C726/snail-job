package com.aizuda.snailjob.client.starter.service;

import com.aizuda.snailjob.client.common.properties.SnailJobProperties;
import com.aizuda.snailjob.client.common.properties.SnailServerInfoService;
import com.aizuda.snailjob.common.core.context.SnailSpringContext;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SnailServerInfoServiceImpl  implements SnailServerInfoService {


    private final SnailJobProperties properties;

    @Override
    public Integer getPort() {
        ServerProperties serverProperties = SnailSpringContext.getBean(ServerProperties.class);
        if (serverProperties != null) {
            return serverProperties.getPort();
        }
        return null;
    }

    @Override
    public SnailJobProperties getSnailJobProperties() {
        return properties;
    }
}
