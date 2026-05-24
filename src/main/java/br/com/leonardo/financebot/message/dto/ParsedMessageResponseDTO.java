package br.com.leonardo.financebot.message.dto;

import br.com.leonardo.financebot.transaction.enums.TransactionType;

import java.math.BigDecimal;

public record ParsedMessageResponseDTO(
        String description,
        BigDecimal amount,
        TransactionType type,
        String categoryName,
        String accountName,
        String paymentMethodName,
        Double confidence
) {
}
