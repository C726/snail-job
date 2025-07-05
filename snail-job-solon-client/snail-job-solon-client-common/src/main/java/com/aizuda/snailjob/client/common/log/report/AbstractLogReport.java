package com.aizuda.snailjob.client.common.log.report;

import com.aizuda.snailjob.client.common.Lifecycle;
import com.aizuda.snailjob.client.common.LogReport;
import com.aizuda.snailjob.client.common.config.SnailJobProperties;
import com.aizuda.snailjob.client.common.window.SlidingRingWindow;
import com.aizuda.snailjob.common.core.window.Listener;
import com.aizuda.snailjob.common.log.SnailJobLog;
import com.aizuda.snailjob.common.log.dto.LogContentDTO;
import com.aizuda.snailjob.server.model.dto.LogTaskDTO;
import com.google.common.collect.Lists;


import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import org.noear.solon.Solon;
import org.noear.solon.annotation.Init;
import org.noear.solon.annotation.Inject;

/**
 * @author xiaowoniu
 * @date 2024-03-20 22:56:53
 * @since 3.2.0
 */
public abstract class AbstractLogReport<T extends LogTaskDTO> implements Lifecycle, LogReport {


    private SlidingRingWindow<LogTaskDTO> slidingWindow;

    @Override
    public void report(LogContentDTO logContentDTO) {
        slidingWindow.add(buildLogTaskDTO(logContentDTO));
    }

    protected abstract T buildLogTaskDTO(LogContentDTO logContentDTO);

    @Override
    public void start() {
        if (Objects.nonNull(slidingWindow)) {
            return;
        }
        SnailJobProperties properties = Solon.context().getBean(SnailJobProperties.class);
        SnailJobProperties.LogSlidingWindowConfig logSlidingWindow = properties.getLogSlidingWindow();

        Listener<LogTaskDTO> reportLogListener = new ReportLogListener();
        ChronoUnit chronoUnit = logSlidingWindow.getChronoUnit();
        Duration duration = Duration.of(logSlidingWindow.getDuration(), chronoUnit);
        slidingWindow= new SlidingRingWindow<>(duration, logSlidingWindow.getTotalThreshold(), Lists.newArrayList(reportLogListener));
    }

    @Override
    public void close() {
        if (Objects.isNull(slidingWindow)) {
            return;
        }

        SnailJobLog.LOCAL.info("AsyncReport Log about to shutdown");
        slidingWindow.shutdown();
        SnailJobLog.LOCAL.info("AsyncReport Log has been shutdown");
    }

    @Init
    public void afterPropertiesSet() throws Exception {
        LogReportFactory.add(this);
    }
}
