package br.com.leonardo.financebot.account.service;

import br.com.leonardo.financebot.account.dto.AccountResponseDTO;
import br.com.leonardo.financebot.account.dto.CreateAccountDTO;
import br.com.leonardo.financebot.account.mapper.AccountMapper;
import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.account.repository.AccountRepository;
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
public class AccountService {

    private final AccountRepository repository;
    private final UserRepository userRepository;
    private final AccountMapper mapper;

    public AccountResponseDTO create(CreateAccountDTO dto) {
        log.info("Creating account. userId={}, accountName={}", dto.userId(), dto.name());

        if (repository.existsByNameAndUserId(dto.name(), dto.userId())) {
            throw new RuntimeException("Account already exists for this user");
        }

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = repository.save(mapper.toEntity(dto, user));
        log.info("Account created. userId={}, accountId={}", user.getId(), account.getId());

        return mapper.toResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountResponseDTO findById(Long id) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return mapper.toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        log.info("Deleting account. accountId={}", id);

        if (!repository.existsById(id)) {
            throw new RuntimeException("Account not found");
        }

        repository.deleteById(id);
        log.info("Account deleted. accountId={}", id);
    }
}
