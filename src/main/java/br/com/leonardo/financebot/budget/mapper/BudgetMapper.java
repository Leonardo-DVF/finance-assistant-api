package br.com.leonardo.financebot.budget.mapper;

import br.com.leonardo.financebot.budget.dto.BudgetResponseDTO;
import br.com.leonardo.financebot.budget.dto.CreateBudgetDTO;
import br.com.leonardo.financebot.budget.model.Budget;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class BudgetMapper {

    public Budget toEntity(CreateBudgetDTO dto, Category category, User user) {
        return new Budget(
                dto.name(),
                dto.amountLimit(),
                dto.month(),
                dto.year(),
                category,
                user
        );
    }

    public BudgetResponseDTO toResponse(Budget budget) {
        return new BudgetResponseDTO(
                budget.getId(),
                budget.getName(),
                budget.getAmountLimit(),
                budget.getMonth(),
                budget.getYear(),
                budget.getCategory().getId(),
                budget.getCategory().getName(),
                budget.getUser().getId(),
                budget.getUser().getName(),
                budget.getCreatedAt()
        );
    }
}
