package br.com.leonardo.financebot.account.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponseDTO(
        Long id,
        String name,
        BigDecimal balance,
        Long userId,
        String userName,
        Instant createdAt
) {
}
