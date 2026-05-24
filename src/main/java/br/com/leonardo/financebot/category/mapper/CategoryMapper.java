package br.com.leonardo.financebot.category.mapper;

import br.com.leonardo.financebot.category.dto.CategoryResponseDTO;
import br.com.leonardo.financebot.category.dto.CreateCategoryDTO;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Category toEntity(CreateCategoryDTO dto, User user) {
        return new Category(dto.name(), dto.type(), user);
    }

    public CategoryResponseDTO toResponse(Category category) {
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getType(),
                category.getUser().getId(),
                category.getUser().getName(),
                category.getCreatedAt()
        );
    }
}
