package com.quickcommerce.observability.metrics;

import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.LongHistogram;
import io.opentelemetry.api.metrics.Meter;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class MetricsService {

    private final Meter meter;

    private final LongCounter ordersProcessedCounter;
    private final LongCounter ordersFailedCounter;
    private final LongHistogram orderProcessingTimeHistogram;

    private final LongCounter paymentsProcessedCounter;
    private final LongCounter paymentsFailedCounter;

    private final LongCounter inventoryUpdatedCounter;

    private final LongCounter httpRequestsCounter;
    private final LongHistogram httpResponseTimeHistogram;

    public MetricsService(Meter meter) {
        this.meter = meter;

        this.ordersProcessedCounter = meter.counterBuilder("orders.processed").build();
        this.ordersFailedCounter = meter.counterBuilder("orders.failed").build();
        this.orderProcessingTimeHistogram = meter.histogramBuilder("order.processing.duration").build();

        this.paymentsProcessedCounter = meter.counterBuilder("payments.processed").build();
        this.paymentsFailedCounter = meter.counterBuilder("payments.failed").build();

        this.inventoryUpdatedCounter = meter.counterBuilder("inventory.updated").build();

        this.httpRequestsCounter = meter.counterBuilder("http.requests").build();
        this.httpResponseTimeHistogram = meter.histogramBuilder("http.response.time").build();
    }

    public void recordOrderProcessed(String status, long duration) {
        ordersProcessedCounter.add(1);
        orderProcessingTimeHistogram.record(duration);
    }

    public void recordOrderFailed(String reason) {
        ordersFailedCounter.add(1);
    }

    public void recordPaymentProcessed() {
        paymentsProcessedCounter.add(1);
    }

    public void recordPaymentFailed() {
        paymentsFailedCounter.add(1);
    }

    public void recordInventoryUpdate() {
        inventoryUpdatedCounter.add(1);
    }

    public void recordHttpRequest(String method, long duration) {
        httpRequestsCounter.add(1);
        httpResponseTimeHistogram.record(duration);
    }
}
