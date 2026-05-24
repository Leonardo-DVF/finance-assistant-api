package br.com.leonardo.financebot.category.repository;

import br.com.leonardo.financebot.category.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameAndUserId(String name, Long userId);

    Optional<Category> findByNameIgnoreCaseAndUserId(String name, Long userId);
}
