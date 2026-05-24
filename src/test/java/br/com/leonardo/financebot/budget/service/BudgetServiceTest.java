package br.com.leonardo.financebot.budget.service;

import br.com.leonardo.financebot.budget.dto.CreateBudgetDTO;
import br.com.leonardo.financebot.budget.mapper.BudgetMapper;
import br.com.leonardo.financebot.budget.model.Budget;
import br.com.leonardo.financebot.budget.repository.BudgetRepository;
import br.com.leonardo.financebot.category.enums.CategoryType;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.category.repository.CategoryRepository;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    private BudgetService service;
    private User user;
    private Category category;

    @BeforeEach
    void setUp() {
        service = new BudgetService(budgetRepository, categoryRepository, userRepository, new BudgetMapper());

        user = new User("Leonardo", "leonardo@example.com");
        user.setId(1L);

        category = new Category("Food", CategoryType.EXPENSE, user);
        category.setId(10L);
    }

    @Test
    void shouldRejectDuplicateBudgetForSameUserMonthAndYear() {
        CreateBudgetDTO dto = budgetDto();
        when(budgetRepository.existsByNameAndMonthAndYearAndUserId("Food", 5, 2026, 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Budget already exists for this user, month and year");

        verify(budgetRepository, never()).save(any());
    }

    @Test
    void shouldRejectCategoryFromAnotherUser() {
        User otherUser = new User("Maria", "maria@example.com");
        otherUser.setId(2L);
        category.setUser(otherUser);

        CreateBudgetDTO dto = budgetDto();
        when(budgetRepository.existsByNameAndMonthAndYearAndUserId("Food", 5, 2026, 1L))
                .thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Category does not belong to this user");

        verify(budgetRepository, never()).save(any());
    }

    @Test
    void shouldCreateBudgetWhenDataIsValid() {
        CreateBudgetDTO dto = budgetDto();
        when(budgetRepository.existsByNameAndMonthAndYearAndUserId("Food", 5, 2026, 1L))
                .thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(budgetRepository.save(any(Budget.class))).thenAnswer(invocation -> {
            Budget budget = invocation.getArgument(0);
            budget.setId(100L);
            budget.setCreatedAt(Instant.now());
            return budget;
        });

        service.create(dto);

        verify(budgetRepository).save(any(Budget.class));
    }

    private CreateBudgetDTO budgetDto() {
        return new CreateBudgetDTO(
                "Food",
                new BigDecimal("1200.00"),
                5,
                2026,
                category.getId(),
                user.getId()
        );
    }
}
