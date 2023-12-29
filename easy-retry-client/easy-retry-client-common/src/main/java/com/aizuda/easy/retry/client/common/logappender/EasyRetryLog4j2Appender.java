package com.aizuda.easy.retry.client.common.logappender;

import com.aizuda.easy.retry.client.common.dto.LogContentDTO;
import com.aizuda.easy.retry.client.common.report.AsyncReportLog;
import com.aizuda.easy.retry.client.common.util.LogUtil;
import com.aizuda.easy.retry.common.core.context.SpringContext;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.Layout;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginAttribute;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import org.apache.logging.log4j.core.util.Booleans;
import org.apache.logging.log4j.core.util.Throwables;
import org.slf4j.MDC;

import java.io.Serializable;
import java.util.Objects;

/**
 * @author wodeyangzipingpingwuqi
 * @date 2023-12-27
 * @since 2.6.0
 */
@Plugin(name = "EasyRetryLog4j2Appender", category = "Core", elementType = "appender", printObject = true)
public class EasyRetryLog4j2Appender extends AbstractAppender {

    /**
     * Log4j2Appender
     *
     * @param name             name
     * @param filter           filter
     * @param layout           layout
     * @param ignoreExceptions ignoreExceptions
     */
    public EasyRetryLog4j2Appender(String name, Filter filter, Layout<? extends Serializable> layout, boolean ignoreExceptions) {
        // Must use deprecated method.
        // Compatible with lower version.
        super(name, filter, layout, ignoreExceptions, Property.EMPTY_ARRAY);
    }

    @Override
    public void append(LogEvent event) {

        // Not job context
        LogContentDTO logContentDTO = LogUtil.getLogContent();
        if (Objects.isNull(LogUtil.getLogContent())) {
            return;
        }

        // Timezone
        logContentDTO.addTimeField("");
        logContentDTO.addTimeStamp(event.getTimeMillis());
        logContentDTO.addLevelField(event.getLevel().name());
        logContentDTO.addThreadField(event.getThreadName());
        String message = event.getMessage().getFormattedMessage();
        logContentDTO.addMessageField(message);

        StackTraceElement source = event.getSource();
        if (source == null && (!event.isIncludeLocation())) {
            event.setIncludeLocation(true);
            source = event.getSource();
            event.setIncludeLocation(false);
        }
        String location = source == null ? "Unknown(Unknown Source)" : source.toString();
        logContentDTO.addLocationField(location);

        String throwable = getThrowableStr(event.getThrown());
        if (throwable != null) {
            logContentDTO.addThrowableField(throwable);
        }

        if (getLayout() != null) {
            logContentDTO.addLogField(new String(getLayout().toByteArray(event)));
        } else {
            logContentDTO.addLogField(message);
        }

        // Merge property map
        MDC.getCopyOfContextMap().forEach(logContentDTO::addField);

        // slidingWindow syncReportLog
        SpringContext.getBeanByType(AsyncReportLog.class).syncReportLog(logContentDTO);
    }

    /**
     * Create Log4j2Appender
     *
     * @param name       name
     * @param filter     filter
     * @param layout     layout
     * @param ignore     ignore
     * @param timeFormat time format
     * @param timeZone   time zone
     * @return Log4j2Appender
     */
    @PluginFactory
    public static EasyRetryLog4j2Appender create(
            @PluginAttribute("name") final String name,
            @PluginElement("Filter") final Filter filter,
            @PluginElement("Layout") Layout<? extends Serializable> layout,
            @PluginAttribute("ignoreExceptions") final String ignore,
            @PluginAttribute("timeFormat") final String timeFormat,
            @PluginAttribute("timeZone") final String timeZone
    ) {
        boolean ignoreExceptions = Booleans.parseBoolean(ignore, false);
        EasyRetryLog4j2Appender log4j2Appender = new EasyRetryLog4j2Appender(name, filter, layout, ignoreExceptions);
        return log4j2Appender;
    }

    private String getThrowableStr(Throwable throwable) {
        if (throwable == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        boolean isFirst = true;
        for (String s : Throwables.toStringList(throwable)) {
            if (isFirst) {
                isFirst = false;
            } else {
                sb.append(System.getProperty("line.separator"));
            }
            sb.append(s);
        }
        return sb.toString();
    }
}
