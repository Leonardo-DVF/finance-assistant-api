package br.com.leonardo.financebot.transaction.dto;

import br.com.leonardo.financebot.transaction.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionDTO(
        @NotBlank(message = "Description is required")
        @Size(max = 120, message = "Description must have at most 120 characters")
        String description,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be positive")
        BigDecimal amount,

        @NotNull(message = "Type is required")
        TransactionType type,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate,

        @NotNull(message = "Category id is required")
        Long categoryId,

        @NotNull(message = "Account id is required")
        Long accountId,

        @NotNull(message = "Payment method id is required")
        Long paymentMethodId,

        @NotNull(message = "User id is required")
        Long userId
) {
}
