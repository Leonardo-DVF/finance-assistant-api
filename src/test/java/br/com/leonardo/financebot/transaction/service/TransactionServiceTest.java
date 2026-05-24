package br.com.leonardo.financebot.transaction.service;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.account.repository.AccountRepository;
import br.com.leonardo.financebot.category.enums.CategoryType;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.category.repository.CategoryRepository;
import br.com.leonardo.financebot.paymentmethod.enums.PaymentMethodType;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.paymentmethod.repository.PaymentMethodRepository;
import br.com.leonardo.financebot.transaction.dto.CreateTransactionDTO;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import br.com.leonardo.financebot.transaction.mapper.TransactionMapper;
import br.com.leonardo.financebot.transaction.model.Transaction;
import br.com.leonardo.financebot.transaction.repository.TransactionRepository;
import br.com.leonardo.financebot.user.model.User;
import br.com.leonardo.financebot.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PaymentMethodRepository paymentMethodRepository;

    @Mock
    private UserRepository userRepository;

    private TransactionService service;
    private User user;
    private Account account;
    private Category category;
    private PaymentMethod paymentMethod;

    @BeforeEach
    void setUp() {
        service = new TransactionService(
                transactionRepository,
                categoryRepository,
                accountRepository,
                paymentMethodRepository,
                userRepository,
                new TransactionMapper()
        );

        user = new User("Leonardo", "leonardo@example.com");
        user.setId(1L);

        account = new Account("Nubank", new BigDecimal("1000.00"), user);
        account.setId(10L);

        category = new Category("Food", CategoryType.EXPENSE, user);
        category.setId(20L);

        paymentMethod = new PaymentMethod("Pix", PaymentMethodType.PIX, account, user);
        paymentMethod.setId(30L);
    }

    @Test
    void shouldSubtractAccountBalanceWhenCreatingExpense() {
        givenExistingFinancialData();
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> persistedTransaction(invocation.getArgument(0)));

        service.create(new CreateTransactionDTO(
                "Grocery",
                new BigDecimal("125.50"),
                TransactionType.EXPENSE,
                LocalDate.of(2026, 5, 10),
                category.getId(),
                account.getId(),
                paymentMethod.getId(),
                user.getId()
        ));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("874.50"));
    }

    @Test
    void shouldAddAccountBalanceWhenCreatingIncome() {
        category = new Category("Salary", CategoryType.INCOME, user);
        category.setId(21L);
        givenExistingFinancialData();
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> persistedTransaction(invocation.getArgument(0)));

        service.create(new CreateTransactionDTO(
                "Salary",
                new BigDecimal("2500.00"),
                TransactionType.INCOME,
                LocalDate.of(2026, 5, 5),
                category.getId(),
                account.getId(),
                paymentMethod.getId(),
                user.getId()
        ));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("3500.00"));
    }

    @Test
    void shouldRejectPaymentMethodFromDifferentAccount() {
        Account otherAccount = new Account("Inter", BigDecimal.ZERO, user);
        otherAccount.setId(99L);
        paymentMethod.setAccount(otherAccount);
        givenExistingFinancialData();

        CreateTransactionDTO dto = new CreateTransactionDTO(
                "Grocery",
                new BigDecimal("10.00"),
                TransactionType.EXPENSE,
                LocalDate.of(2026, 5, 10),
                category.getId(),
                account.getId(),
                paymentMethod.getId(),
                user.getId()
        );

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Payment method does not belong to this account");
    }

    private void givenExistingFinancialData() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(categoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
        when(accountRepository.findById(account.getId())).thenReturn(Optional.of(account));
        when(paymentMethodRepository.findById(paymentMethod.getId())).thenReturn(Optional.of(paymentMethod));
    }

    private Transaction persistedTransaction(Transaction transaction) {
        transaction.setId(100L);
        transaction.setCreatedAt(Instant.now());
        return transaction;
    }
}
