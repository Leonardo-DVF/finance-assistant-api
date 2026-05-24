package br.com.leonardo.financebot.paymentmethod.service;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.account.repository.AccountRepository;
import br.com.leonardo.financebot.paymentmethod.dto.CreatePaymentMethodDTO;
import br.com.leonardo.financebot.paymentmethod.dto.PaymentMethodResponseDTO;
import br.com.leonardo.financebot.paymentmethod.mapper.PaymentMethodMapper;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.paymentmethod.repository.PaymentMethodRepository;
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
public class PaymentMethodService {

    private final PaymentMethodRepository repository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PaymentMethodMapper mapper;

    public PaymentMethodResponseDTO create(CreatePaymentMethodDTO dto) {
        log.info("Creating payment method. userId={}, accountId={}, paymentMethodName={}, type={}",
                dto.userId(), dto.accountId(), dto.name(), dto.type());

        if (repository.existsByNameAndUserId(dto.name(), dto.userId())) {
            throw new RuntimeException("Payment method already exists for this user");
        }

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Account account = accountRepository.findById(dto.accountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (!Objects.equals(account.getUser().getId(), user.getId())) {
            throw new RuntimeException("Account does not belong to this user");
        }

        PaymentMethod paymentMethod = repository.save(mapper.toEntity(dto, account, user));
        log.info("Payment method created. userId={}, accountId={}, paymentMethodId={}",
                user.getId(), account.getId(), paymentMethod.getId());

        return mapper.toResponse(paymentMethod);
    }

    @Transactional(readOnly = true)
    public PaymentMethodResponseDTO findById(Long id) {
        PaymentMethod paymentMethod = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        return mapper.toResponse(paymentMethod);
    }

    @Transactional(readOnly = true)
    public List<PaymentMethodResponseDTO> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        log.info("Deleting payment method. paymentMethodId={}", id);

        if (!repository.existsById(id)) {
            throw new RuntimeException("Payment method not found");
        }

        repository.deleteById(id);
        log.info("Payment method deleted. paymentMethodId={}", id);
    }
}
