package cc.wdev.platform.commons.autoconfigure.core;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;

/**
 * @author elvea
 */
public class CoreLogbackAutoConfiguration implements InitializingBean {

    private final ObjectProvider<OpenTelemetry> openTelemetry;

    public CoreLogbackAutoConfiguration(ObjectProvider<OpenTelemetry> openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    @Override
    public void afterPropertiesSet() {
        this.openTelemetry.ifAvailable(OpenTelemetryAppender::install);
    }

}
