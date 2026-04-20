package com.example.sagasample.model;

import java.util.List;

public record SagaResult(
        String orderId,
        SagaStatus status,
        List<SagaStep> completedSteps,
        List<SagaStep> compensatedSteps,
        String message) {
}
