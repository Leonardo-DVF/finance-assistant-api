package br.com.leonardo.financebot;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Sql(statements = {
        "delete from transactions",
        "delete from budgets",
        "delete from payment_methods",
        "delete from accounts",
        "delete from categories",
        "delete from telegram_link_codes",
        "delete from telegram_user_links",
        "delete from users"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class FinanceFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateMainFinancialFlowAndUpdateAccountBalance() throws Exception {
        Long userId = createUser();
        Long accountId = createAccount(userId);
        Long incomeCategoryId = createCategory("Salary", "INCOME", userId);
        Long expenseCategoryId = createCategory("Food", "EXPENSE", userId);
        Long paymentMethodId = createPaymentMethod(accountId, userId);

        createTransaction(
                "May salary",
                "5000.00",
                "INCOME",
                "2026-05-05",
                incomeCategoryId,
                accountId,
                paymentMethodId,
                userId
        );
        createTransaction(
                "Grocery",
                "238.70",
                "EXPENSE",
                "2026-05-10",
                expenseCategoryId,
                accountId,
                paymentMethodId,
                userId
        );

        mockMvc.perform(get("/accounts/{id}", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(6261.30));

        mockMvc.perform(get("/transactions")
                        .param("userId", userId.toString())
                        .param("type", "EXPENSE")
                        .param("month", "5")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].description").value("Grocery"))
                .andExpect(jsonPath("$[0].amount").value(238.70));
    }

    @Test
    void shouldReturnBadRequestForInvalidUserPayload() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "invalid-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasSize(2)));
    }

    private Long createUser() throws Exception {
        String location = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Leonardo",
                                  "email": "leonardo@example.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(location);
    }

    private Long createAccount(Long userId) throws Exception {
        String response = mockMvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Nubank",
                                  "initialBalance": 1500.00,
                                  "userId": %d
                                }
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private Long createCategory(String name, String type, Long userId) throws Exception {
        String response = mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "type": "%s",
                                  "userId": %d
                                }
                                """.formatted(name, type, userId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private Long createPaymentMethod(Long accountId, Long userId) throws Exception {
        String response = mockMvc.perform(post("/payment-methods")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Pix",
                                  "type": "PIX",
                                  "accountId": %d,
                                  "userId": %d
                                }
                                """.formatted(accountId, userId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private void createTransaction(
            String description,
            String amount,
            String type,
            String transactionDate,
            Long categoryId,
            Long accountId,
            Long paymentMethodId,
            Long userId
    ) throws Exception {
        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "%s",
                                  "amount": %s,
                                  "type": "%s",
                                  "transactionDate": "%s",
                                  "categoryId": %d,
                                  "accountId": %d,
                                  "paymentMethodId": %d,
                                  "userId": %d
                                }
                                """.formatted(description, amount, type, transactionDate, categoryId, accountId, paymentMethodId, userId)))
                .andExpect(status().isCreated());
    }

    private Long extractId(String json) {
        return Long.valueOf(json.replaceFirst("(?s).*\"id\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
