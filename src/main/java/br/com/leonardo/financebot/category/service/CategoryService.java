package br.com.leonardo.financebot.category.service;

import br.com.leonardo.financebot.category.dto.CategoryResponseDTO;
import br.com.leonardo.financebot.category.dto.CreateCategoryDTO;
import br.com.leonardo.financebot.category.mapper.CategoryMapper;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.category.repository.CategoryRepository;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CategoryService {

    private final CategoryRepository repository;
    private final UserRepository userRepository;
    private final CategoryMapper mapper;

    public CategoryResponseDTO create(CreateCategoryDTO dto) {
        log.info("Creating category. userId={}, categoryName={}, type={}", dto.userId(), dto.name(), dto.type());

        if (repository.existsByNameAndUserId(dto.name(), dto.userId())) {
            throw new RuntimeException("Category already exists for this user");
        }

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = repository.save(mapper.toEntity(dto, user));
        log.info("Category created. userId={}, categoryId={}", user.getId(), category.getId());

        return mapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO findById(Long id) {
        Category category = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return mapper.toResponse(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        log.info("Deleting category. categoryId={}", id);

        if (!repository.existsById(id)) {
            throw new RuntimeException("Category not found");
        }

        repository.deleteById(id);
        log.info("Category deleted. categoryId={}", id);
    }
}
