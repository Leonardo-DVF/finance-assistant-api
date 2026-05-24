package br.com.leonardo.financebot.telegram.service;

import br.com.leonardo.financebot.telegram.dto.TelegramLinkCodeResponseDTO;
import br.com.leonardo.financebot.telegram.model.TelegramLinkCode;
import br.com.leonardo.financebot.telegram.repository.TelegramLinkCodeRepository;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TelegramLinkCodeService {

    private static final int CODE_MIN = 100000;
    private static final int CODE_BOUND = 900000;
    private static final long CODE_TTL_SECONDS = 600;

    private final TelegramLinkCodeRepository repository;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public TelegramLinkCodeResponseDTO create(Long userId) {
        log.info("Creating Telegram link code. userId={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String code = generateUniqueCode();
        TelegramLinkCode linkCode = repository.save(
                new TelegramLinkCode(code, user, Instant.now().plusSeconds(CODE_TTL_SECONDS))
        );
        log.info("Telegram link code created. userId={}, expiresAt={}", user.getId(), linkCode.getExpiresAt());

        return new TelegramLinkCodeResponseDTO(linkCode.getCode(), user.getId(), linkCode.getExpiresAt());
    }

    public User consume(String code) {
        log.info("Consuming Telegram link code.");

        TelegramLinkCode linkCode = repository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Invalid link code"));

        if (linkCode.getUsed()) {
            throw new RuntimeException("Link code already used");
        }

        if (linkCode.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Link code expired");
        }

        linkCode.setUsed(true);
        log.info("Telegram link code consumed. userId={}", linkCode.getUser().getId());

        return linkCode.getUser();
    }

    private String generateUniqueCode() {
        String code;

        do {
            code = String.valueOf(CODE_MIN + secureRandom.nextInt(CODE_BOUND));
        } while (repository.existsByCode(code));

        return code;
    }
}
