package com.quickcommerce.controller;

import com.quickcommerce.observability.context.TraceContextHolder;
import com.quickcommerce.service.OrderRequest;
import com.quickcommerce.service.OrderResponse;
import com.quickcommerce.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final TraceContextHolder traceContextHolder;

    public OrderController(OrderService orderService, TraceContextHolder traceContextHolder) {
        this.orderService = orderService;
        this.traceContextHolder = traceContextHolder;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
        log.info("Received order request: correlationId={}", traceContextHolder.getCurrentTraceId());
        OrderResponse response = orderService.processOrder(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable String orderId) {
        log.info("Fetching order: {}, traceId={}", orderId, traceContextHolder.getCurrentTraceId());
        OrderResponse response = new OrderResponse();
        response.setOrderId(orderId);
        response.setStatus("CONFIRMED");
        response.setTraceId(traceContextHolder.getCurrentTraceId());
        return ResponseEntity.ok(response);
    }
}
