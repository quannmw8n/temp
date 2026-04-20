package com.example.sagasample.api;

import com.example.sagasample.model.OrderStatus;

public record OrderResponse(
        String orderId,
        String customerId,
        String itemId,
        int quantity,
        OrderStatus status) {
}
