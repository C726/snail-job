package com.aizuda.snailjob.client.common.event;

import lombok.Data;

/**
 * @author zc
 */
@Data
public class SnailEvent {

    private String name;

    public SnailEvent(String name){
        this.name = name;
    }
}
