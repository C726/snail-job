package com.aizuda.snailjob.client.common.event;



/**
 * @author xiaowoniu
 * @date 2024-03-14 21:17:55
 * @since 3.1.1
 */
public class SnailChannelReconnectEvent extends SnailEvent {
    private static final String SOURCE = "ChannelReconnect";

    public SnailChannelReconnectEvent() {
        super(SOURCE);
    }
}
