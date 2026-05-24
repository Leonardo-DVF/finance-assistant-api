package br.com.leonardo.financebot.budget.service;

import br.com.leonardo.financebot.budget.dto.BudgetResponseDTO;
import br.com.leonardo.financebot.budget.dto.CreateBudgetDTO;
import br.com.leonardo.financebot.budget.mapper.BudgetMapper;
import br.com.leonardo.financebot.budget.model.Budget;
import br.com.leonardo.financebot.budget.repository.BudgetRepository;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.category.repository.CategoryRepository;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BudgetService {

    private final BudgetRepository repository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final BudgetMapper mapper;

    public BudgetResponseDTO create(CreateBudgetDTO dto) {
        log.info("Creating budget. userId={}, categoryId={}, month={}, year={}",
                dto.userId(), dto.categoryId(), dto.month(), dto.year());

        if (repository.existsByNameAndMonthAndYearAndUserId(dto.name(), dto.month(), dto.year(), dto.userId())) {
            throw new RuntimeException("Budget already exists for this user, month and year");
        }

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (!Objects.equals(category.getUser().getId(), user.getId())) {
            throw new RuntimeException("Category does not belong to this user");
        }

        Budget budget = repository.save(mapper.toEntity(dto, category, user));
        log.info("Budget created. userId={}, budgetId={}", user.getId(), budget.getId());

        return mapper.toResponse(budget);
    }

    @Transactional(readOnly = true)
    public BudgetResponseDTO findById(Long id) {
        Budget budget = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget not found"));

        return mapper.toResponse(budget);
    }

    @Transactional(readOnly = true)
    public List<BudgetResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        log.info("Deleting budget. budgetId={}", id);

        if (!repository.existsById(id)) {
            throw new RuntimeException("Budget not found");
        }

        repository.deleteById(id);
        log.info("Budget deleted. budgetId={}", id);
    }
}
