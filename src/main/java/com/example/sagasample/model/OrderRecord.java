package com.example.sagasample.model;

public record OrderRecord(String orderId, String customerId, String itemId, int quantity, OrderStatus status) {
}
