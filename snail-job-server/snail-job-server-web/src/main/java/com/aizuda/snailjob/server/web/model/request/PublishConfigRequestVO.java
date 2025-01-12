package com.aizuda.snailjob.server.web.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

/**
 * <p>
 *
 * </p>
 *
 * @author opensnail
 * @date 2024-12-22
 */
@Data
public class PublishConfigRequestVO {

    /**
     * 组名称
     */
    @NotBlank(message = "组名称不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$", message = "仅支持长度为1~64字符且类型为数字、字母、下划线和短横线")
    private String groupName;

    /**
     * 配置名称
     */
    @NotBlank(message = "配置名称不能为空")
    private String configName;

    private String ipv4;

    private String ipv6;

    private String exposedPorts;

    private Integer autoRemove;

    private String network;

//    private Integer openStdin;

    private Integer restartPolicy;

    private Integer cpuShares;

    private Integer nanoCpus;

    private Integer memory;

    private List<EnvConfigVO> envs;

    private List<EnvConfigVO> labels;
}
