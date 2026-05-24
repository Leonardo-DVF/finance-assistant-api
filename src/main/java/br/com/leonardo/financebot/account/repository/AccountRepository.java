package br.com.leonardo.financebot.account.repository;

import br.com.leonardo.financebot.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByNameAndUserId(String name, Long userId);

    Optional<Account> findByNameIgnoreCaseAndUserId(String name, Long userId);

    List<Account> findByUserId(Long userId);
}
