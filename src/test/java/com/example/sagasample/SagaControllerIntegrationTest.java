package com.example.sagasample;

import com.example.sagasample.api.CreateOrderRequest;
import com.example.sagasample.model.FailAtStage;
import com.example.sagasample.model.OrderStatus;
import com.example.sagasample.model.SagaStatus;
import com.example.sagasample.model.SagaStep;
import com.example.sagasample.service.InventoryService;
import com.example.sagasample.service.OrderService;
import com.example.sagasample.service.PaymentService;
import com.example.sagasample.service.SagaOrchestratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SagaControllerIntegrationTest {

    @Autowired
    private SagaOrchestratorService sagaOrchestratorService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        orderService.reset();
        inventoryService.reset();
        paymentService.reset();
    }

    @Test
    void shouldCompleteSagaWhenNoFailure() {
        CreateOrderRequest request = new CreateOrderRequest(
                "order-success-1",
                "customer-1",
                "ITEM-1",
                2,
                FailAtStage.NONE);

        var result = sagaOrchestratorService.placeOrder(request);

        assertThat(result.status()).isEqualTo(SagaStatus.COMPLETED);
        assertThat(result.completedSteps()).containsExactly(
                SagaStep.CREATE_ORDER,
                SagaStep.RESERVE_INVENTORY,
                SagaStep.PROCESS_PAYMENT,
                SagaStep.CONFIRM_ORDER);
        assertThat(result.compensatedSteps()).isEmpty();
        assertThat(orderService.getOrder("order-success-1").status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(sagaOrchestratorService.inventoryAvailable("ITEM-1")).isEqualTo(98);
        assertThat(sagaOrchestratorService.isPaid("order-success-1")).isTrue();
    }

    @Test
    void shouldCompensateWhenPaymentFails() {
        CreateOrderRequest request = new CreateOrderRequest(
                "order-fail-1",
                "customer-1",
                "ITEM-1",
                3,
                FailAtStage.PAYMENT);

        var result = sagaOrchestratorService.placeOrder(request);

        assertThat(result.status()).isEqualTo(SagaStatus.COMPENSATED);
        assertThat(result.completedSteps()).containsExactly(
                SagaStep.CREATE_ORDER,
                SagaStep.RESERVE_INVENTORY);
        assertThat(result.compensatedSteps()).isEqualTo(List.of(
                SagaStep.RESERVE_INVENTORY,
                SagaStep.CREATE_ORDER));
        assertThat(orderService.getOrder("order-fail-1").status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(sagaOrchestratorService.inventoryAvailable("ITEM-1")).isEqualTo(100);
        assertThat(sagaOrchestratorService.isPaid("order-fail-1")).isFalse();
    }
}
