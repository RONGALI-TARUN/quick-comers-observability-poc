package com.quickcommerce.observability.filter;

import com.quickcommerce.observability.context.TraceContextHolder;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.TextMapGetter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class TraceContextFilter extends OncePerRequestFilter {

    private final OpenTelemetry openTelemetry;
    private final TraceContextHolder traceContextHolder;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {
        Context extractedContext = openTelemetry.getPropagators().getTextMapPropagator()
                .extract(Context.current(), request, new TextMapGetter<HttpServletRequest>() {
                    @Override
                    public Iterable<String> keys(HttpServletRequest carrier) {
                        return carrier.getHeaderNames() == null ? java.util.Collections.emptyList() : java.util.Collections.list(carrier.getHeaderNames());
                    }

                    @Override
                    public String get(HttpServletRequest carrier, String key) {
                        return carrier.getHeader(key);
                    }
                });

        Tracer tracer = traceContextHolder.getTracer("http-server");
        Span span = tracer.spanBuilder(request.getMethod() + " " + request.getRequestURI())
                .setParent(extractedContext)
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            traceContextHolder.setupMDCFromCurrentSpan();

            span.setAttribute("http.method", request.getMethod());
            span.setAttribute("http.url", request.getRequestURI());

            log.info("Incoming request processed with traceId: {}", traceContextHolder.getCurrentTraceId());

            filterChain.doFilter(request, response);

            span.setAttribute("http.status_code", response.getStatus());
        } catch (Exception e) {
            span.recordException(e);
            span.setAttribute("error", true);
            throw e;
        } finally {
            span.end();
            traceContextHolder.clearMDCContext();
        }
    }
}
