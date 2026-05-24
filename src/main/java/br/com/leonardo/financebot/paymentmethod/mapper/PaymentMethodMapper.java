package br.com.leonardo.financebot.paymentmethod.mapper;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.paymentmethod.dto.CreatePaymentMethodDTO;
import br.com.leonardo.financebot.paymentmethod.dto.PaymentMethodResponseDTO;
import br.com.leonardo.financebot.paymentmethod.model.PaymentMethod;
import br.com.leonardo.financebot.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodMapper {

    public PaymentMethod toEntity(CreatePaymentMethodDTO dto, Account account, User user) {
        return new PaymentMethod(dto.name(), dto.type(), account, user);
    }

    public PaymentMethodResponseDTO toResponse(PaymentMethod paymentMethod) {
        return new PaymentMethodResponseDTO(
                paymentMethod.getId(),
                paymentMethod.getName(),
                paymentMethod.getType(),
                paymentMethod.getAccount().getId(),
                paymentMethod.getAccount().getName(),
                paymentMethod.getUser().getId(),
                paymentMethod.getUser().getName(),
                paymentMethod.getCreatedAt()
        );
    }
}
