package com.aizuda.snailjob.client.common.event;



/**
 * @author xiaowoniu
 * @date 2024-03-14 21:23:29
 * @since 3.1.0
 */
public class SnailClientStartingEvent extends SnailEvent {
    private static final String SOURCE = "SnailJobStarting";

    public SnailClientStartingEvent() {
        super(SOURCE);
    }
}
