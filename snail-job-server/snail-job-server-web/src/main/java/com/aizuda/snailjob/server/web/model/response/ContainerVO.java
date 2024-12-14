package com.aizuda.snailjob.server.web.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class ContainerVO {

    private String id;

    private String name;

    private String image;

    private String status;

    private String state;

    private List<ContainerPortVO> ports;

    @Data
    public static class ContainerPortVO {
        private String ip;
        private Integer privatePort;
        private Integer publicPort;
        private String type;
    }

}
