package br.com.leonardo.financebot.transaction.dto;

import br.com.leonardo.financebot.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TransactionResponseDTO(
        Long id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDate transactionDate,
        Long categoryId,
        String categoryName,
        Long accountId,
        String accountName,
        Long paymentMethodId,
        String paymentMethodName,
        Long userId,
        String userName,
        Instant createdAt
) {
}
