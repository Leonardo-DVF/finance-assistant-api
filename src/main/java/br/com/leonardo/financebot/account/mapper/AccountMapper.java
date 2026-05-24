package br.com.leonardo.financebot.account.mapper;

import br.com.leonardo.financebot.account.dto.AccountResponseDTO;
import br.com.leonardo.financebot.account.dto.CreateAccountDTO;
import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public Account toEntity(CreateAccountDTO dto, User user) {
        return new Account(dto.name(), dto.initialBalance(), user);
    }

    public AccountResponseDTO toResponse(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getName(),
                account.getBalance(),
                account.getUser().getId(),
                account.getUser().getName(),
                account.getCreatedAt()
        );
    }
}
