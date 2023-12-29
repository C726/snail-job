package com.aizuda.easy.retry.client.common.report;

import com.aizuda.easy.retry.client.common.Lifecycle;
import com.aizuda.easy.retry.client.common.Report;
import com.aizuda.easy.retry.client.common.config.EasyRetryProperties;
import com.aizuda.easy.retry.client.common.dto.LogContentDTO;
import com.aizuda.easy.retry.client.common.window.SlidingWindow;
import com.aizuda.easy.retry.common.core.util.JsonUtil;
import com.aizuda.easy.retry.server.model.dto.LogTaskDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 异步上报日志数据
 *
 * @author wodeyangzipingpingwuqi
 * @date 2023-12-27
 * @since 2.6.0
 */
@Component
@Slf4j
public class AsyncReportLog implements Lifecycle, Report {

    @Autowired
    private EasyRetryProperties easyRetryProperties;

    private SlidingWindow<LogTaskDTO> slidingWindow;

    /**
     * 异步上报到服务端, 若当前处于远程重试阶段不会进行执行上报
     */
    public Boolean syncReportLog(LogContentDTO logContent) {

        LogTaskDTO logTaskDTO = buildLogTaskDTO(logContent);
        slidingWindow.add(logTaskDTO);
        return Boolean.TRUE;
    }

    @Override
    public void start() {

        EasyRetryProperties.SlidingWindowConfig slidingWindowConfig = easyRetryProperties.getSlidingWindow();

        slidingWindow = SlidingWindow
                .Builder
                .<LogTaskDTO>newBuilder()
                .withTotalThreshold(slidingWindowConfig.getTotalThreshold())
                .withWindowTotalThreshold(slidingWindowConfig.getWindowTotalThreshold())
                .withDuration(slidingWindowConfig.getDuration(), slidingWindowConfig.getChronoUnit())
                .withListener(new ReportLogListener())
                .build();

        slidingWindow.start();
    }

    @Override
    public void close() {
        log.info("AsyncReport Log about to shutdown");
        if (Objects.nonNull(slidingWindow)) {
            slidingWindow.end();
        }
        log.info("AsyncReport Log has been shutdown");
    }

    /**
     * 构建上报任务对象
     *
     * @return logContent 上报服务端对象
     */
    protected LogTaskDTO buildLogTaskDTO(LogContentDTO logContent) {
        LogTaskDTO logTaskDTO = new LogTaskDTO();
        logTaskDTO.setMessage(JsonUtil.toJsonString(logContent.getFieldList()));
        return logTaskDTO;
    }

    @Override
    public boolean supports(boolean async) {
        return false;
    }

    @Override
    public boolean report(String scene, String targetClassName, Object[] args) {
        return false;
    }
}
