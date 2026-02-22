package com.quickcommerce.observability.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.context.propagation.TextMapPropagator;
import io.opentelemetry.exporter.jaeger.thrift.JaegerThriftSpanExporter;
import io.opentelemetry.exporter.otlp.metrics.OtlpGrpcMetricExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.export.PeriodicMetricReader;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.semconv.resource.attributes.ResourceAttributes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ObservabilityConfig {

    @Value("${service.name:quick-commerce-service}")
    private String serviceName;

    @Value("${service.version:1.0.0}")
    private String serviceVersion;

    @Value("${otel.jaeger.endpoint:http://localhost:14250}")
    private String jaegerEndpoint;

    @Value("${otel.metrics.endpoint:http://localhost:4317}")
    private String metricsEndpoint;

    @Bean
    public OpenTelemetry openTelemetry() {
        Resource resource = Resource.getDefault()
                .merge(Resource.create(Attributes.of(
                        ResourceAttributes.SERVICE_NAME, serviceName,
                        ResourceAttributes.SERVICE_VERSION, serviceVersion,
                        ResourceAttributes.SERVICE_INSTANCE_ID, getHostname()
                )));

        SdkTracerProvider tracerProvider = SdkTracerProvider.builder()
                .setResource(resource)
                .addSpanProcessor(BatchSpanProcessor.builder(jaegerSpanExporter()).build())
                .build();

        SdkMeterProvider meterProvider = SdkMeterProvider.builder()
                .setResource(resource)
                .registerMetricReader(PeriodicMetricReader.builder(otlpMetricExporter()).build())
                .build();

        return OpenTelemetrySdk.builder()
                .setTracerProvider(tracerProvider)
                .setMeterProvider(meterProvider)
                .setPropagators(ContextPropagators.create(
                        TextMapPropagator.composite(W3CTraceContextPropagator.getInstance())
                ))
                .buildAndRegisterGlobal();
    }

    @Bean
    public JaegerThriftSpanExporter jaegerSpanExporter() {
        return JaegerThriftSpanExporter.builder()
                .setEndpoint(jaegerEndpoint)
                .build();
    }

    @Bean
    public OtlpGrpcMetricExporter otlpMetricExporter() {
        return OtlpGrpcMetricExporter.builder()
                .setEndpoint(metricsEndpoint)
                .build();
    }

        @Bean
        public io.opentelemetry.api.metrics.Meter meter(OpenTelemetry openTelemetry) {
                return openTelemetry.getMeter("quick-commerce-meter");
        }

    private String getHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }
}
