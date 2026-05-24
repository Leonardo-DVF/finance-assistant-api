package br.com.leonardo.financebot.transaction.repository;

import br.com.leonardo.financebot.transaction.model.Transaction;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findTop5ByUserIdOrderByTransactionDateDescIdDesc(Long userId);

    List<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateDescIdDesc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
            SELECT t
            FROM Transaction t
            WHERE (:userId IS NULL OR t.user.id = :userId)
              AND (:type IS NULL OR t.type = :type)
              AND (:categoryId IS NULL OR t.category.id = :categoryId)
              AND (:accountId IS NULL OR t.account.id = :accountId)
              AND (:month IS NULL OR MONTH(t.transactionDate) = :month)
              AND (:year IS NULL OR YEAR(t.transactionDate) = :year)
            ORDER BY t.transactionDate DESC, t.id DESC
            """)
    List<Transaction> findWithFilters(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("categoryId") Long categoryId,
            @Param("accountId") Long accountId,
            @Param("month") Integer month,
            @Param("year") Integer year
    );
}
