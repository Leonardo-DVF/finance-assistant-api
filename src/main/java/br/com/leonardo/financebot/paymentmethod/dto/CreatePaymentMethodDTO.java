package br.com.leonardo.financebot.paymentmethod.dto;

import br.com.leonardo.financebot.paymentmethod.enums.PaymentMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePaymentMethodDTO(
        @NotBlank(message = "Name is required")
        @Size(max = 80, message = "Name must have at most 80 characters")
        String name,

        @NotNull(message = "Type is required")
        PaymentMethodType type,

        @NotNull(message = "Account id is required")
        Long accountId,

        @NotNull(message = "User id is required")
        Long userId
) {
}
