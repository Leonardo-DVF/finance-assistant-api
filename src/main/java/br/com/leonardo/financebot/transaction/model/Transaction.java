package br.com.leonardo.financebot.transaction.model;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import br.com.leonardo.financebot.user.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Column(nullable = false)
    private LocalDate transactionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_method_id", nullable = false)
    private PaymentMethod paymentMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public Transaction(
            String description,
            BigDecimal amount,
            TransactionType type,
            LocalDate transactionDate,
            Category category,
            Account account,
            PaymentMethod paymentMethod,
            User user
    ) {
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.transactionDate = transactionDate;
        this.category = category;
        this.account = account;
        this.paymentMethod = paymentMethod;
        this.user = user;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }
}
