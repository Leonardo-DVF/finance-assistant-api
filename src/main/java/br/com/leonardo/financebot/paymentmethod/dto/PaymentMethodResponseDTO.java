package br.com.leonardo.financebot.paymentmethod.dto;

import br.com.leonardo.financebot.paymentmethod.enums.PaymentMethodType;

import java.time.Instant;

public record PaymentMethodResponseDTO(
        Long id,
        String name,
        PaymentMethodType type,
        Long accountId,
        String accountName,
        Long userId,
        String userName,
        Instant createdAt
) {
}
