package com.quickcommerce.observability.context;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TraceContextHolder {

    private final OpenTelemetry openTelemetry;

    @Autowired
    public TraceContextHolder(OpenTelemetry openTelemetry) {
        this.openTelemetry = openTelemetry;
    }

    public Tracer getTracer(String instrumentationName) {
        return openTelemetry.getTracer(instrumentationName, "1.0.0");
    }

    public void setupMDCFromCurrentSpan() {
        Span currentSpan = Span.current();
        if (currentSpan.isRecording()) {
            String traceId = currentSpan.getSpanContext().getTraceId();
            String spanId = currentSpan.getSpanContext().getSpanId();

            MDC.put("traceId", traceId);
            MDC.put("spanId", spanId);
            MDC.put("correlationId", traceId);
        }
    }

    public void clearMDCContext() {
        MDC.clear();
    }

    public String getCurrentTraceId() {
        return MDC.get("traceId");
    }

    public String getCurrentSpanId() {
        return MDC.get("spanId");
    }
}
