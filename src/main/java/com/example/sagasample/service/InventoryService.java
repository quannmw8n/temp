package com.example.sagasample.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventoryService {

    private static final Map<String, Integer> INITIAL_STOCK = Map.of(
            "ITEM-1", 100,
            "ITEM-2", 50);

    private final Map<String, Integer> stockByItem = new ConcurrentHashMap<>();
    private final Map<String, Integer> reservedByOrder = new ConcurrentHashMap<>();

    public InventoryService() {
        stockByItem.putAll(INITIAL_STOCK);
    }

    public void reserve(String orderId, String itemId, int quantity, boolean shouldFail) {
        if (shouldFail) {
            throw new IllegalStateException("Inventory reservation failed for order " + orderId);
        }
        int available = stockByItem.getOrDefault(itemId, 0);
        if (available < quantity) {
            throw new IllegalStateException("Not enough stock for item " + itemId);
        }
        stockByItem.put(itemId, available - quantity);
        reservedByOrder.put(orderId, quantity);
    }

    public void release(String orderId, String itemId) {
        Integer quantity = reservedByOrder.remove(orderId);
        if (quantity == null) {
            return;
        }
        int available = stockByItem.getOrDefault(itemId, 0);
        stockByItem.put(itemId, available + quantity);
    }

    public int available(String itemId) {
        return stockByItem.getOrDefault(itemId, 0);
    }

    public void reset() {
        stockByItem.clear();
        stockByItem.putAll(INITIAL_STOCK);
        reservedByOrder.clear();
    }
}
