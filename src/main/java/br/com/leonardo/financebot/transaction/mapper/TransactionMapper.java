package br.com.leonardo.financebot.transaction.mapper;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.category.model.Category;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.transaction.dto.CreateTransactionDTO;
import br.com.leonardo.financebot.transaction.dto.TransactionResponseDTO;
import br.com.leonardo.financebot.transaction.model.Transaction;
import br.com.leonardo.financebot.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public Transaction toEntity(
            CreateTransactionDTO dto,
            Category category,
            Account account,
            PaymentMethod paymentMethod,
            User user
    ) {
        return new Transaction(
                dto.description(),
                dto.amount(),
                dto.type(),
                dto.transactionDate(),
                category,
                account,
                paymentMethod,
                user
        );
    }

    public TransactionResponseDTO toResponse(Transaction transaction) {
        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getTransactionDate(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getAccount().getId(),
                transaction.getAccount().getName(),
                transaction.getPaymentMethod().getId(),
                transaction.getPaymentMethod().getName(),
                transaction.getUser().getId(),
                transaction.getUser().getName(),
                transaction.getCreatedAt()
        );
    }
}
