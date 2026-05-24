package br.com.leonardo.financebot.category.dto;

import br.com.leonardo.financebot.category.enums.CategoryType;

import java.time.Instant;

public record CategoryResponseDTO(
        Long id,
        String name,
        CategoryType type,
        Long userId,
        String userName,
        Instant createdAt
) {
}
