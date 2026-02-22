package com.quickcommerce.service;

import com.quickcommerce.observability.context.TraceContextHolder;
import com.quickcommerce.observability.metrics.MetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final TraceContextHolder traceContextHolder;
    private final MetricsService metricsService;
    private final PaymentService paymentService;
    private final InventoryService inventoryService;

    public OrderService(TraceContextHolder traceContextHolder, MetricsService metricsService,
                        PaymentService paymentService, InventoryService inventoryService) {
        this.traceContextHolder = traceContextHolder;
        this.metricsService = metricsService;
        this.paymentService = paymentService;
        this.inventoryService = inventoryService;
    }

    public OrderResponse processOrder(OrderRequest request) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("Processing order: {}", request.getOrderId());

            // Reserve inventory
            inventoryService.reserveInventory(request.getItems());
            metricsService.recordInventoryUpdate();

            // Process payment
            paymentService.processPayment(request.getPaymentDetails(), request.getTotalAmount());
            metricsService.recordPaymentProcessed();

            OrderResponse response = new OrderResponse();
            response.setOrderId(request.getOrderId());
            response.setStatus("CONFIRMED");
            response.setTraceId(traceContextHolder.getCurrentTraceId());

            metricsService.recordOrderProcessed("SUCCESS", System.currentTimeMillis() - startTime);
            return response;
        } catch (Exception e) {
            metricsService.recordOrderFailed(e.getMessage());
            log.error("Error processing order", e);
            throw e;
        }
    }
}
