package br.com.leonardo.financebot.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ParseMessageRequestDTO(
        @NotNull(message = "User id is required")
        Long userId,

        @NotBlank(message = "Message is required")
        String message
) {
}
