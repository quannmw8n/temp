package com.example.sagasample.api;

import com.example.sagasample.service.InventoryService;
import com.example.sagasample.service.OrderService;
import com.example.sagasample.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/state")
public class ServiceStateController {

    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final OrderService orderService;

    public ServiceStateController(
            InventoryService inventoryService,
            PaymentService paymentService,
            OrderService orderService) {
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
        this.orderService = orderService;
    }

    @GetMapping("/inventory/{itemId}")
    public Map<String, Object> getInventory(@PathVariable String itemId) {
        return Map.of(
                "itemId", itemId,
                "available", inventoryService.available(itemId));
    }

    @GetMapping("/payments/{orderId}")
    public Map<String, Object> getPayment(@PathVariable String orderId) {
        return Map.of(
                "orderId", orderId,
                "paid", paymentService.isPaid(orderId));
    }

    @DeleteMapping("/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        orderService.reset();
        inventoryService.reset();
        paymentService.reset();
    }
}
