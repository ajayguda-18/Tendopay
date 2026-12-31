package com.samplebank.card.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CardIssueRequest(
        @NotBlank(message = "applicationId is required.")
        String applicationId,

        @NotBlank(message = "status is required.")
        String status,

        @NotNull(message = "score is required.")
        Integer score,

        String identityReference
) {
}
