package br.com.leonardo.financebot.budget.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateBudgetDTO(
        @NotBlank(message = "Name is required")
        @Size(max = 80, message = "Name must have at most 80 characters")
        String name,

        @NotNull(message = "Amount limit is required")
        @Positive(message = "Amount limit must be positive")
        BigDecimal amountLimit,

        @NotNull(message = "Month is required")
        @Min(value = 1, message = "Month must be between 1 and 12")
        @Max(value = 12, message = "Month must be between 1 and 12")
        Integer month,

        @NotNull(message = "Year is required")
        @Min(value = 1900, message = "Year must be greater than or equal to 1900")
        Integer year,

        @NotNull(message = "Category id is required")
        Long categoryId,

        @NotNull(message = "User id is required")
        Long userId
) {
}
