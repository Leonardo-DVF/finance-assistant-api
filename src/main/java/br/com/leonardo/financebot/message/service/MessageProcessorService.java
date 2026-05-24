package br.com.leonardo.financebot.message.service;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.account.repository.AccountRepository;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.category.repository.CategoryRepository;
import br.com.leonardo.financebot.message.dto.ParseMessageRequestDTO;
import br.com.leonardo.financebot.message.dto.ParsedMessageResponseDTO;
import br.com.leonardo.financebot.message.dto.ProcessedMessageResponseDTO;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.paymentmethod.repository.PaymentMethodRepository;
import br.com.leonardo.financebot.transaction.dto.CreateTransactionDTO;
import br.com.leonardo.financebot.transaction.dto.TransactionResponseDTO;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import br.com.leonardo.financebot.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProcessorService {

    private static final double MIN_CONFIDENCE = 0.75;

    private final MessageParserService parserService;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final TransactionService transactionService;

    public ProcessedMessageResponseDTO process(ParseMessageRequestDTO dto) {
        log.info("Processing financial message. userId={}, messageLength={}", dto.userId(), dto.message().length());

        ParsedMessageResponseDTO parsedMessage = parseWithFallback(dto);
        log.info("Message parsed. userId={}, type={}, categoryName={}, accountName={}, paymentMethodName={}, confidence={}",
                dto.userId(),
                parsedMessage.type(),
                parsedMessage.categoryName(),
                parsedMessage.accountName(),
                parsedMessage.paymentMethodName(),
                parsedMessage.confidence());

        validateParsedMessage(parsedMessage);

        Category category = categoryRepository
                .findByNameIgnoreCaseAndUserId(parsedMessage.categoryName(), dto.userId())
                .orElseThrow(() -> new RuntimeException("Category not found for parsed message"));

        Account account = accountRepository
                .findByNameIgnoreCaseAndUserId(parsedMessage.accountName(), dto.userId())
                .orElseThrow(() -> new RuntimeException("Account not found for parsed message"));

        PaymentMethod paymentMethod = findPaymentMethod(parsedMessage, account, dto.userId());

        CreateTransactionDTO transactionDTO = new CreateTransactionDTO(
                parsedMessage.description(),
                parsedMessage.amount(),
                parsedMessage.type(),
                LocalDate.now(),
                category.getId(),
                account.getId(),
                paymentMethod.getId(),
                dto.userId()
        );

        TransactionResponseDTO transaction = transactionService.create(transactionDTO);
        log.info("Financial message processed. userId={}, transactionId={}", dto.userId(), transaction.id());

        return new ProcessedMessageResponseDTO(
                buildFriendlyMessage(transaction),
                transaction
        );
    }

    private ParsedMessageResponseDTO parseWithFallback(ParseMessageRequestDTO dto) {
        ParsedMessageResponseDTO parsedMessage = parserService.parse(dto);

        if (parsedMessage.confidence() >= MIN_CONFIDENCE) {
            return parsedMessage;
        }

        throw new RuntimeException("Message confidence is too low");
    }

    private PaymentMethod findPaymentMethod(ParsedMessageResponseDTO parsedMessage, Account account, Long userId) {
        if (parsedMessage.paymentMethodName() != null) {
            return paymentMethodRepository
                    .findByNameIgnoreCaseAndUserId(parsedMessage.paymentMethodName(), userId)
                    .orElseThrow(() -> new RuntimeException("Payment method not found for parsed message"));
        }

        return paymentMethodRepository
                .findFirstByAccountIdAndUserId(account.getId(), userId)
                .orElseThrow(() -> new RuntimeException("Payment method not found for account"));
    }

    private void validateParsedMessage(ParsedMessageResponseDTO parsedMessage) {
        if (parsedMessage.description() == null) {
            throw new RuntimeException("Could not identify transaction description");
        }

        if (parsedMessage.amount() == null) {
            throw new RuntimeException("Could not identify transaction amount");
        }

        if (parsedMessage.amount().signum() <= 0) {
            throw new RuntimeException("Transaction amount must be positive");
        }

        if (parsedMessage.categoryName() == null) {
            throw new RuntimeException("Could not identify transaction category");
        }

        if (parsedMessage.accountName() == null) {
            throw new RuntimeException("Could not identify transaction account");
        }
    }

    private String buildFriendlyMessage(TransactionResponseDTO transaction) {
        String transactionLabel = transaction.type() == TransactionType.INCOME ? "Income" : "Expense";

        return String.format(
                "%s registered: %s - %s in %s. Current balance: %s.",
                transactionLabel,
                transaction.description(),
                formatCurrency(transaction.amount()),
                transaction.accountName(),
                formatCurrency(getCurrentAccountBalance(transaction))
        );
    }

    private BigDecimal getCurrentAccountBalance(TransactionResponseDTO transaction) {
        Account account = accountRepository.findById(transaction.accountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return account.getBalance();
    }

    private String formatCurrency(BigDecimal value) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        return formatter.format(value);
    }
}
