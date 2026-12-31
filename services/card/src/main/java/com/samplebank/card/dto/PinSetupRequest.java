package com.samplebank.card.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PinSetupRequest(
        @NotBlank(message = "cardId is required.")
        String cardId,

        @NotBlank(message = "identityReference is required.")
        String identityReference,

        @NotBlank(message = "temporaryPin is required.")
        @Pattern(regexp = "\\d{4}", message = "temporaryPin must be a 4-digit PIN.")
        String temporaryPin,

        @NotBlank(message = "newPin is required.")
        @Pattern(regexp = "\\d{4}", message = "newPin must be a 4-digit PIN.")
        String newPin,

        @NotBlank(message = "confirmPin is required.")
        @Pattern(regexp = "\\d{4}", message = "confirmPin must be a 4-digit PIN.")
        String confirmPin
) {
}
