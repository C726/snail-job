package com.aizuda.snailjob.server.web.model.response;

import lombok.Data;

/**
 * <p>
 *
 * </p>
 *
 * @author opensnail
 * @date 2024-12-22
 */
@Data
public class PublishConfigResponseVO {

    private Long id;

    /**
     * 命名空间id
     */
    private String namespaceId;

    /**
     * 组名称
     */
    private String groupName;

    /**
     * 配置名称
     */
    private String configName;

    private String ipv4;

    private String ipv6;

    private String exposedPorts;

    private Integer autoRemove;

    private String network;

    private Integer restartPolicy;

    private Integer cpuShares;

    private Integer nanoCpus;

    private Integer memory;

    private String env;

    private String labels;
}
