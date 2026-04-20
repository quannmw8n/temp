package com.example.sagasample.service;

import com.example.sagasample.api.CreateOrderRequest;
import com.example.sagasample.model.FailAtStage;
import com.example.sagasample.model.SagaResult;
import com.example.sagasample.model.SagaStatus;
import com.example.sagasample.model.SagaStep;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class SagaOrchestratorService {

    private static final int PRICE_PER_UNIT = 10;

    private final OrderService orderService;
    private final InventoryService inventoryService;
    private final PaymentService paymentService;

    public SagaOrchestratorService(
            OrderService orderService,
            InventoryService inventoryService,
            PaymentService paymentService) {
        this.orderService = orderService;
        this.inventoryService = inventoryService;
        this.paymentService = paymentService;
    }

    public SagaResult placeOrder(CreateOrderRequest request) {
        List<SagaStep> completed = new ArrayList<>();
        List<SagaStep> compensated = new ArrayList<>();

        try {
            orderService.createPendingOrder(
                    request.orderId(),
                    request.customerId(),
                    request.itemId(),
                    request.quantity());
            completed.add(SagaStep.CREATE_ORDER);

            inventoryService.reserve(
                    request.orderId(),
                    request.itemId(),
                    request.quantity(),
                    request.failAtStage() == FailAtStage.INVENTORY);
            completed.add(SagaStep.RESERVE_INVENTORY);

            int paymentAmount = request.quantity() * PRICE_PER_UNIT;
            paymentService.charge(
                    request.orderId(),
                    paymentAmount,
                    request.failAtStage() == FailAtStage.PAYMENT);
            completed.add(SagaStep.PROCESS_PAYMENT);

            orderService.confirmOrder(request.orderId());
            completed.add(SagaStep.CONFIRM_ORDER);

            return new SagaResult(
                    request.orderId(),
                    SagaStatus.COMPLETED,
                    List.copyOf(completed),
                    List.of(),
                    "Saga completed successfully");
        } catch (RuntimeException ex) {
            compensate(request, completed, compensated);
            return new SagaResult(
                    request.orderId(),
                    SagaStatus.COMPENSATED,
                    List.copyOf(completed),
                    List.copyOf(compensated),
                    "Saga compensated after failure: " + ex.getMessage());
        }
    }

    private void compensate(CreateOrderRequest request, List<SagaStep> completed, List<SagaStep> compensated) {
        List<SagaStep> reverseOrder = new ArrayList<>(completed);
        Collections.reverse(reverseOrder);
        for (SagaStep step : reverseOrder) {
            switch (step) {
                case CONFIRM_ORDER -> {
                    orderService.cancelOrder(request.orderId());
                    compensated.add(SagaStep.CONFIRM_ORDER);
                }
                case PROCESS_PAYMENT -> {
                    paymentService.refund(request.orderId());
                    compensated.add(SagaStep.PROCESS_PAYMENT);
                }
                case RESERVE_INVENTORY -> {
                    inventoryService.release(request.orderId(), request.itemId());
                    compensated.add(SagaStep.RESERVE_INVENTORY);
                }
                case CREATE_ORDER -> {
                    orderService.cancelOrder(request.orderId());
                    compensated.add(SagaStep.CREATE_ORDER);
                }
            }
        }
    }

    public int inventoryAvailable(String itemId) {
        return inventoryService.available(itemId);
    }

    public boolean isPaid(String orderId) {
        return paymentService.isPaid(orderId);
    }
}
