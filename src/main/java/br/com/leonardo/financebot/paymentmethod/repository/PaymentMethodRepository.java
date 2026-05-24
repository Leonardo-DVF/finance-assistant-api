package br.com.leonardo.financebot.paymentmethod.repository;

import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    boolean existsByNameAndUserId(String name, Long userId);

    Optional<PaymentMethod> findByNameIgnoreCaseAndUserId(String name, Long userId);

    Optional<PaymentMethod> findFirstByAccountIdAndUserId(Long accountId, Long userId);
}
