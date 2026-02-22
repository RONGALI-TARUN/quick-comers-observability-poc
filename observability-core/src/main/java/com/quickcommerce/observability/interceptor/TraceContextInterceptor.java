package com.quickcommerce.observability.interceptor;

import com.quickcommerce.observability.context.TraceContextHolder;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.context.propagation.TextMapSetter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class TraceContextInterceptor implements ClientHttpRequestInterceptor {

    private final OpenTelemetry openTelemetry;
    private final TraceContextHolder traceContextHolder;

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                       ClientHttpRequestExecution execution) throws IOException {
        openTelemetry.getPropagators().getTextMapPropagator()
                .inject(io.opentelemetry.context.Context.current(), request,
                        new TextMapSetter<HttpRequest>() {
                            @Override
                            public void set(HttpRequest carrier, String key, String value) {
                                carrier.getHeaders().set(key, value);
                            }
                        });

        log.debug("Trace context propagated to downstream service: traceId={}",
                traceContextHolder.getCurrentTraceId());

        return execution.execute(request, body);
    }
}
