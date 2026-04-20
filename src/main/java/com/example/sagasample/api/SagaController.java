package com.example.sagasample.api;

import com.example.sagasample.model.OrderRecord;
import com.example.sagasample.model.SagaResult;
import com.example.sagasample.service.OrderService;
import com.example.sagasample.service.SagaOrchestratorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class SagaController {

    private final SagaOrchestratorService sagaOrchestratorService;
    private final OrderService orderService;

    public SagaController(SagaOrchestratorService sagaOrchestratorService, OrderService orderService) {
        this.sagaOrchestratorService = sagaOrchestratorService;
        this.orderService = orderService;
    }

    @PostMapping("/saga")
    public SagaResult placeOrderWithSaga(@Valid @RequestBody CreateOrderRequest request) {
        return sagaOrchestratorService.placeOrder(request);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable String orderId) {
        OrderRecord record = orderService.getOrder(orderId);
        return new OrderResponse(
                record.orderId(),
                record.customerId(),
                record.itemId(),
                record.quantity(),
                record.status());
    }
}
