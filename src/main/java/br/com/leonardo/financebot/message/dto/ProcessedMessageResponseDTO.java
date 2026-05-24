package br.com.leonardo.financebot.message.dto;

import br.com.leonardo.financebot.transaction.dto.TransactionResponseDTO;

public record ProcessedMessageResponseDTO(
        String message,
        TransactionResponseDTO transaction
) {
}
