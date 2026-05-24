package br.com.leonardo.financebot.budget.repository;

import br.com.leonardo.financebot.budget.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    boolean existsByNameAndMonthAndYearAndUserId(String name, Integer month, Integer year, Long userId);
}
