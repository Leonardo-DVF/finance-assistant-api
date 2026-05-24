package br.com.leonardo.financebot.telegram.repository;

import br.com.leonardo.financebot.telegram.model.TelegramLinkCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramLinkCodeRepository extends JpaRepository<TelegramLinkCode, Long> {

    boolean existsByCode(String code);

    Optional<TelegramLinkCode> findByCode(String code);
}
