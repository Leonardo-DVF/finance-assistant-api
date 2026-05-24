package br.com.leonardo.financebot.budget.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record BudgetResponseDTO(
        Long id,
        String name,
        BigDecimal amountLimit,
        Integer month,
        Integer year,
        Long categoryId,
        String categoryName,
        Long userId,
        String userName,
        Instant createdAt
) {
}
