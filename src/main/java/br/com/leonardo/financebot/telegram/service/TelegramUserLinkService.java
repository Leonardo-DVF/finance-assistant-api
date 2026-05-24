package br.com.leonardo.financebot.telegram.service;

import br.com.leonardo.financebot.telegram.dto.TelegramUserLinkResultDTO;
import br.com.leonardo.financebot.telegram.model.TelegramUserLink;
import br.com.leonardo.financebot.telegram.repository.TelegramUserLinkRepository;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TelegramUserLinkService {

    private final TelegramUserLinkRepository repository;
    private final UserRepository userRepository;
    private final TelegramLinkCodeService linkCodeService;

    public TelegramUserLinkResultDTO link(Long chatId, String telegramUsername, Long userId) {
        log.info("Linking Telegram chat to user by user id. chatId={}, userId={}", chatId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return link(chatId, telegramUsername, user);
    }

    public TelegramUserLinkResultDTO linkByCode(Long chatId, String telegramUsername, String code) {
        log.info("Linking Telegram chat to user by code. chatId={}", chatId);

        User user = linkCodeService.consume(code);

        return link(chatId, telegramUsername, user);
    }

    private TelegramUserLinkResultDTO link(Long chatId, String telegramUsername, User user) {
        TelegramUserLink link = repository.findByChatId(chatId)
                .orElseGet(() -> new TelegramUserLink(chatId, telegramUsername, user));

        link.setTelegramUsername(telegramUsername);
        link.setUser(user);

        repository.save(link);
        log.info("Telegram chat linked. chatId={}, userId={}", chatId, user.getId());

        return new TelegramUserLinkResultDTO(user.getId(), user.getName());
    }

    @Transactional(readOnly = true)
    public Long findUserIdByChatId(Long chatId) {
        return repository.findByChatId(chatId)
                .map(link -> link.getUser().getId())
                .orElseThrow(() -> new RuntimeException("Telegram chat is not linked to a user. Generate a link code and use /link CODE"));
    }
}
