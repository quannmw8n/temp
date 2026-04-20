package com.example.sagasample.api;

import com.example.sagasample.model.FailAtStage;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotBlank String orderId,
        @NotBlank String customerId,
        @NotBlank String itemId,
        @Min(1) int quantity,
        @NotNull FailAtStage failAtStage) {
}
