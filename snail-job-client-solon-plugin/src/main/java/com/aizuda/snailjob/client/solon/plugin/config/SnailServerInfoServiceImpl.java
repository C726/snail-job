package com.aizuda.snailjob.client.solon.plugin.config;

import com.aizuda.snailjob.client.common.properties.SnailJobProperties;
import com.aizuda.snailjob.client.common.properties.SnailServerInfoService;
import lombok.RequiredArgsConstructor;
import org.noear.solon.Solon;
import org.noear.solon.annotation.BindProps;
import org.springframework.stereotype.Component;

/**
 * @author zc
 */
@Component
@RequiredArgsConstructor
public class SnailServerInfoServiceImpl implements SnailServerInfoService {




    @Override
    public Integer getPort() {
        return Solon.cfg().serverPort();
    }

    @Override
    public SnailJobProperties getSnailJobProperties() {
       return Solon.context().getBean(SnailJobProperties.class);
    }
}
