package com.aizuda.snailjob.client.common.event;

/**
 * @author: opensnail
 * @date : 2024-04-15
 * @since : 3.3.0
 */
public class SnailServerStartFailedEvent extends SnailEvent {

    private static final String SOURCE = "SnailServerStartFailed";

    public SnailServerStartFailedEvent() {
        super(SOURCE);
    }

}
