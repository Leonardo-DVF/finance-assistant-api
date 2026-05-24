package br.com.leonardo.financebot.transaction.service;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.account.repository.AccountRepository;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.category.repository.CategoryRepository;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.paymentmethod.repository.PaymentMethodRepository;
import br.com.leonardo.financebot.transaction.dto.CreateTransactionDTO;
import br.com.leonardo.financebot.transaction.dto.TransactionResponseDTO;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import br.com.leonardo.financebot.transaction.mapper.TransactionMapper;
import br.com.leonardo.financebot.transaction.model.Transaction;
import br.com.leonardo.financebot.transaction.repository.TransactionRepository;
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
public class TransactionService {

    private final TransactionRepository repository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;
    private final TransactionMapper mapper;

    public TransactionResponseDTO create(CreateTransactionDTO dto) {
        log.info("Creating transaction. userId={}, accountId={}, categoryId={}, paymentMethodId={}, type={}, date={}",
                dto.userId(), dto.accountId(), dto.categoryId(), dto.paymentMethodId(), dto.type(), dto.transactionDate());

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Account account = accountRepository.findById(dto.accountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        PaymentMethod paymentMethod = paymentMethodRepository.findById(dto.paymentMethodId())
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        validateSameUser(category.getUser().getId(), user.getId(), "Category does not belong to this user");
        validateSameUser(account.getUser().getId(), user.getId(), "Account does not belong to this user");
        validateSameUser(paymentMethod.getUser().getId(), user.getId(), "Payment method does not belong to this user");
        validateSameAccount(paymentMethod.getAccount().getId(), account.getId());

        updateAccountBalance(account, dto);

        Transaction transaction = repository.save(mapper.toEntity(dto, category, account, paymentMethod, user));
        log.info("Transaction created. userId={}, transactionId={}, accountId={}, type={}",
                user.getId(), transaction.getId(), account.getId(), transaction.getType());

        return mapper.toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponseDTO findById(Long id) {
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        return mapper.toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> findAll(
            Long userId,
            TransactionType type,
            Long categoryId,
            Long accountId,
            Integer month,
            Integer year
    ) {
        validateMonth(month);

        return repository.findWithFilters(userId, type, categoryId, accountId, month, year)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public void delete(Long id) {
        log.info("Deleting transaction. transactionId={}", id);

        if (!repository.existsById(id)) {
            throw new RuntimeException("Transaction not found");
        }

        repository.deleteById(id);
        log.info("Transaction deleted. transactionId={}", id);
    }

    private void validateSameUser(Long resourceUserId, Long userId, String message) {
        if (!Objects.equals(resourceUserId, userId)) {
            throw new RuntimeException(message);
        }
    }

    private void validateSameAccount(Long paymentMethodAccountId, Long accountId) {
        if (!Objects.equals(paymentMethodAccountId, accountId)) {
            throw new RuntimeException("Payment method does not belong to this account");
        }
    }

    private void updateAccountBalance(Account account, CreateTransactionDTO dto) {
        if (dto.type() == TransactionType.INCOME) {
            account.setBalance(account.getBalance().add(dto.amount()));
            return;
        }

        account.setBalance(account.getBalance().subtract(dto.amount()));
    }

    private void validateMonth(Integer month) {
        if (month != null && (month < 1 || month > 12)) {
            throw new RuntimeException("Month must be between 1 and 12");
        }
    }
}
