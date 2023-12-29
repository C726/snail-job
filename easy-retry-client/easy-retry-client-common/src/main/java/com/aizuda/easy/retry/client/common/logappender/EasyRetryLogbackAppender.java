package com.aizuda.easy.retry.client.common.logappender;

import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.spi.StackTraceElementProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import com.aizuda.easy.retry.client.common.dto.LogContentDTO;
import com.aizuda.easy.retry.client.common.report.AsyncReportLog;
import com.aizuda.easy.retry.client.common.util.LogUtil;
import com.aizuda.easy.retry.common.core.context.SpringContext;

import java.util.Objects;

/**
 * @author wodeyangzipingpingwuqi
 * @date 2023-12-27
 * @since 2.6.0
 */
public class EasyRetryLogbackAppender<E> extends UnsynchronizedAppenderBase<E> {

    protected Encoder<E> encoder;

    @Override
    public void start() {
        super.start();
    }

    @Override
    protected void append(E eventObject) {

        if (!(eventObject instanceof LoggingEvent)) {
            return;
        }

        // Prepare processing
        ((LoggingEvent) eventObject).prepareForDeferredProcessing();

        LoggingEvent event = (LoggingEvent) eventObject;
        LogContentDTO logContentDTO = LogUtil.getLogContent();

        // Not job context
        if (Objects.isNull(logContentDTO)) {
            return;
        }

        // Timezone
        logContentDTO.addTimeField(event.getTimeStamp() + "");
        logContentDTO.addTimeStamp(event.getTimeStamp());
        logContentDTO.addLevelField(event.getLevel().levelStr);
        logContentDTO.addThreadField(event.getThreadName());
        logContentDTO.addMessageField(event.getFormattedMessage());
        logContentDTO.addLocationField(getLocationField(event));
        logContentDTO.addThrowableField(getThrowableField(event));
        logContentDTO.addLogField(getLogField(event, eventObject));

        // Merge property map
        event.getMDCPropertyMap().forEach(logContentDTO::addField);

        // slidingWindow syncReportLog
        SpringContext.getBeanByType(AsyncReportLog.class).syncReportLog(logContentDTO);
    }

    private String getLogField(LoggingEvent event, E eventObject) {
        if (this.encoder != null) {
            return new String(this.encoder.encode(eventObject));
        } else {
            return event.getMessage();
        }
    }

    private String getThrowableField(LoggingEvent event) {
        IThrowableProxy iThrowableProxy = event.getThrowableProxy();
        if (iThrowableProxy != null) {
            String throwable = getExceptionInfo(iThrowableProxy);
            throwable += formatThrowable(event.getThrowableProxy().getStackTraceElementProxyArray());
            return throwable;
        }
        return null;
    }

    private String getLocationField(LoggingEvent event) {
        StackTraceElement[] caller = event.getCallerData();
        if (caller != null && caller.length > 0) {
            return caller[0].toString();
        }
        return null;
    }

    private String formatThrowable(StackTraceElementProxy[] stackTraceElementProxyArray) {
        StringBuilder builder = new StringBuilder();
        for (StackTraceElementProxy step : stackTraceElementProxyArray) {
            builder.append(CoreConstants.LINE_SEPARATOR);
            String string = step.toString();
            builder.append(CoreConstants.TAB).append(string);
            ThrowableProxyUtil.subjoinPackagingData(builder, step);
        }
        return builder.toString();
    }

    private String getExceptionInfo(IThrowableProxy iThrowableProxy) {
        String s = iThrowableProxy.getClassName();
        String message = iThrowableProxy.getMessage();
        return (message != null) ? (s + ": " + message) : s;
    }
}
