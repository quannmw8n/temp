package com.example.sagasample.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentService {

    private final Map<String, Integer> capturedPayments = new ConcurrentHashMap<>();

    public void charge(String orderId, int amount, boolean shouldFail) {
        if (shouldFail) {
            throw new IllegalStateException("Payment failed for order " + orderId);
        }
        capturedPayments.put(orderId, amount);
    }

    public void refund(String orderId) {
        capturedPayments.remove(orderId);
    }

    public boolean isPaid(String orderId) {
        return capturedPayments.containsKey(orderId);
    }

    public void reset() {
        capturedPayments.clear();
    }
}
