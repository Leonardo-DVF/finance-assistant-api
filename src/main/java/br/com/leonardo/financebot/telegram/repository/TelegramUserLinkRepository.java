package br.com.leonardo.financebot.telegram.repository;

import br.com.leonardo.financebot.telegram.model.TelegramUserLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramUserLinkRepository extends JpaRepository<TelegramUserLink, Long> {

    Optional<TelegramUserLink> findByChatId(Long chatId);
}
