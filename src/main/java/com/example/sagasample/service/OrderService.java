package com.example.sagasample.service;

import com.example.sagasample.model.OrderRecord;
import com.example.sagasample.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {

    private final Map<String, OrderRecord> orders = new ConcurrentHashMap<>();

    public void createPendingOrder(String orderId, String customerId, String itemId, int quantity) {
        if (orders.containsKey(orderId)) {
            throw new IllegalStateException("Order already exists: " + orderId);
        }
        OrderRecord order = new OrderRecord(orderId, customerId, itemId, quantity, OrderStatus.PENDING);
        orders.put(orderId, order);
    }

    public void confirmOrder(String orderId) {
        OrderRecord current = requireOrder(orderId);
        orders.put(orderId, new OrderRecord(
                current.orderId(),
                current.customerId(),
                current.itemId(),
                current.quantity(),
                OrderStatus.CONFIRMED));
    }

    public void cancelOrder(String orderId) {
        OrderRecord current = requireOrder(orderId);
        orders.put(orderId, new OrderRecord(
                current.orderId(),
                current.customerId(),
                current.itemId(),
                current.quantity(),
                OrderStatus.CANCELLED));
    }

    public OrderRecord getOrder(String orderId) {
        return requireOrder(orderId);
    }

    public void reset() {
        orders.clear();
    }

    private OrderRecord requireOrder(String orderId) {
        OrderRecord order = orders.get(orderId);
        if (order == null) {
            throw new IllegalStateException("Order not found: " + orderId);
        }
        return order;
    }
}
