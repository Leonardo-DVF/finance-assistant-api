package br.com.leonardo.financebot.telegram.dto;

import java.time.Instant;

public record TelegramLinkCodeResponseDTO(
        String code,
        Long userId,
        Instant expiresAt
) {
}
