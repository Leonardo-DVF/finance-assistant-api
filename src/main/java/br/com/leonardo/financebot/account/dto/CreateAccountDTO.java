package br.com.leonardo.financebot.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateAccountDTO(
        @NotBlank(message = "Name is required")
        @Size(max = 80, message = "Name must have at most 80 characters")
        String name,

        @NotNull(message = "Initial balance is required")
        BigDecimal initialBalance,

        @NotNull(message = "User id is required")
        Long userId
) {
}
