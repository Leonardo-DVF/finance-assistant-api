package br.com.leonardo.financebot.telegram.dto;

import jakarta.validation.constraints.NotNull;

public record CreateTelegramLinkCodeDTO(
        @NotNull(message = "User id is required")
        Long userId
) {
}
