package br.com.leonardo.financebot.message.service;

import br.com.leonardo.financebot.message.dto.ParseMessageRequestDTO;
import br.com.leonardo.financebot.message.dto.ParsedMessageResponseDTO;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MessageParserServiceTest {

    private final MessageParserService service = new MessageParserService();

    @Test
    void shouldParseExpenseMessageWithAmountCategoryAccountAndPaymentMethod() {
        ParsedMessageResponseDTO response = service.parse(
                new ParseMessageRequestDTO(1L, "spent 35.50 on groceries with nubank pix")
        );

        assertThat(response.description()).isEqualTo("groceries");
        assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("35.50"));
        assertThat(response.type()).isEqualTo(TransactionType.EXPENSE);
        assertThat(response.categoryName()).isEqualTo("Food");
        assertThat(response.accountName()).isEqualTo("Nubank");
        assertThat(response.paymentMethodName()).isEqualTo("Pix");
        assertThat(response.confidence()).isGreaterThanOrEqualTo(0.95);
    }

    @Test
    void shouldParseIncomeMessageAndDefaultCategoryToSalary() {
        ParsedMessageResponseDTO response = service.parse(
                new ParseMessageRequestDTO(1L, "received 1500 freelance nubank pix")
        );

        assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("1500"));
        assertThat(response.type()).isEqualTo(TransactionType.INCOME);
        assertThat(response.categoryName()).isEqualTo("Salary");
        assertThat(response.accountName()).isEqualTo("Nubank");
        assertThat(response.paymentMethodName()).isEqualTo("Pix");
    }

    @Test
    void shouldReturnLowConfidenceWhenMessageHasNoRecognizedFinancialData() {
        ParsedMessageResponseDTO response = service.parse(
                new ParseMessageRequestDTO(1L, "random reminder without value")
        );

        assertThat(response.amount()).isNull();
        assertThat(response.categoryName()).isNull();
        assertThat(response.accountName()).isNull();
        assertThat(response.paymentMethodName()).isNull();
        assertThat(response.confidence()).isLessThan(0.75);
    }
}
