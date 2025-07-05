package com.aizuda.snailjob.client.common.init;

import com.aizuda.snailjob.client.common.Lifecycle;
import com.aizuda.snailjob.client.common.event.SnailClientClosedEvent;
import com.aizuda.snailjob.client.common.event.SnailClientClosingEvent;
import com.aizuda.snailjob.common.core.util.SnailJobVersion;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.event.AppLoadEndEvent;
import org.noear.solon.core.event.AppStopEndEvent;
import org.noear.solon.core.event.EventBus;
import org.noear.solon.core.event.EventListener;

/**
 * 系统关闭监听器
 *
 * @author: opensnail
 * @date : 2021-11-19 19:00
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SnailJobCloseListener implements EventListener<AppStopEndEvent> {

    private final List<Lifecycle> lifecycleList;

    @Override
    public void onEvent(AppStopEndEvent snailEvent) throws Throwable {
        log.info("snail-job client about to shutdown v{}", SnailJobVersion.getVersion());
        EventBus.publish(new SnailClientClosingEvent());
        lifecycleList.forEach(Lifecycle::close);
        EventBus.publish(new SnailClientClosedEvent());
        log.info("snail-job client closed successfully v{}", SnailJobVersion.getVersion());
    }
}
