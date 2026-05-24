package br.com.leonardo.financebot.category.dto;

import br.com.leonardo.financebot.category.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCategoryDTO(
        @NotBlank(message = "Name is required")
        @Size(max = 80, message = "Name must have at most 80 characters")
        String name,

        @NotNull(message = "Type is required")
        CategoryType type,

        @NotNull(message = "User id is required")
        Long userId
) {
}
