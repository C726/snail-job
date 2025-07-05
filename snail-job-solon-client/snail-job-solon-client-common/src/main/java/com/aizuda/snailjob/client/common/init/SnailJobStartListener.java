package com.aizuda.snailjob.client.common.init;

import com.aizuda.snailjob.client.common.Lifecycle;
import com.aizuda.snailjob.client.common.event.SnailClientStartedEvent;
import com.aizuda.snailjob.client.common.event.SnailClientStartingEvent;
import com.aizuda.snailjob.common.core.constant.SystemConstants;
import com.aizuda.snailjob.common.core.util.SnailJobVersion;
import com.aizuda.snailjob.common.log.SnailJobLog;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.noear.solon.annotation.Component;
import org.noear.solon.core.event.AppInitEndEvent;
import org.noear.solon.core.event.AppLoadEndEvent;
import org.noear.solon.core.event.EventBus;
import org.noear.solon.core.event.EventListener;
import org.slf4j.helpers.MessageFormatter;

/**
 * 系统启动监听器
 *
 * @author: opensnail
 * @date : 2021-11-19 19:00
 */
@Component
@RequiredArgsConstructor
public class SnailJobStartListener implements EventListener<AppLoadEndEvent> {

    private final List<Lifecycle> lifecycleList;
    private volatile boolean isStarted = false;


    @Override
    public void onEvent(AppLoadEndEvent appLoadEndEvent) throws Throwable {
        if (isStarted) {
            SnailJobLog.LOCAL.info("snail-job client already started v{}",
                SnailJobVersion.getVersion());
            return;
        }
        System.out.println(
            MessageFormatter.format(SystemConstants.LOGO, SnailJobVersion.getVersion())
                .getMessage());
        SnailJobLog.LOCAL.info("snail-job client is preparing to start... v{}",
            SnailJobVersion.getVersion());
        EventBus.publish(new SnailClientStartingEvent());
        lifecycleList.forEach(Lifecycle::start);
        EventBus.publish(new SnailClientStartedEvent());
        isStarted = true;
        SnailJobLog.LOCAL.info("snail-job client started successfully v{}",
            SnailJobVersion.getVersion());
    }
}
