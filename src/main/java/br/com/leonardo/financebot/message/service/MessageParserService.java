package br.com.leonardo.financebot.message.service;

import br.com.leonardo.financebot.message.dto.ParseMessageRequestDTO;
import br.com.leonardo.financebot.message.dto.ParsedMessageResponseDTO;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MessageParserService {

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(\\d+(?:[\\.,]\\d{1,2})?)");

    private static final List<String> INCOME_KEYWORDS = List.of(
            "salary", "received", "earned", "income", "bonus", "freelance", "payment received", "deposit",
            "paycheck", "got paid"
    );

    private static final List<String> EXPENSE_KEYWORDS = List.of(
            "spent", "paid", "bought", "purchase", "market", "grocery", "groceries", "uber", "ifood",
            "restaurant", "fuel", "gas", "cinema", "netflix", "spotify", "pharmacy", "rent"
    );

    private static final Map<String, List<String>> CATEGORY_KEYWORDS = Map.of(
            "Food", List.of("market", "grocery", "groceries", "ifood", "restaurant", "snack", "food", "bakery", "supermarket"),
            "Transportation", List.of("uber", "bus", "fuel", "gas", "99", "taxi", "subway", "transportation"),
            "Leisure", List.of("cinema", "netflix", "spotify", "concert", "leisure", "bar"),
            "Health", List.of("pharmacy", "medicine", "appointment", "doctor", "dentist"),
            "Housing", List.of("rent", "condo", "electricity", "water", "internet"),
            "Salary", List.of("salary", "freelance", "income", "bonus", "received", "deposit", "paycheck")
    );

    private static final Map<String, List<String>> ACCOUNT_KEYWORDS = Map.of(
            "Nubank", List.of("nubank"),
            "Inter", List.of("inter", "inter bank"),
            "Flash", List.of("flash"),
            "Cash", List.of("cash")
    );

    private static final Map<String, List<String>> PAYMENT_METHOD_KEYWORDS = Map.of(
            "Nubank Credit", List.of("nubank credit", "nubank credit card"),
            "Inter Debit", List.of("inter debit", "inter debit card"),
            "Pix", List.of("pix"),
            "Cash", List.of("cash"),
            "Flash", List.of("flash")
    );

    public ParsedMessageResponseDTO parse(ParseMessageRequestDTO dto) {
        String normalizedMessage = normalize(dto.message());
        BigDecimal amount = extractAmount(normalizedMessage);
        TransactionType type = identifyType(normalizedMessage);
        String categoryName = identifyCategory(normalizedMessage, type);
        String accountName = identifyAccount(normalizedMessage);
        String paymentMethodName = identifyPaymentMethod(normalizedMessage);
        String description = extractDescription(normalizedMessage, amount);
        Double confidence = calculateConfidence(description, amount, type, categoryName, accountName, paymentMethodName);

        return new ParsedMessageResponseDTO(
                description,
                amount,
                type,
                categoryName,
                accountName,
                paymentMethodName,
                confidence
        );
    }

    private BigDecimal extractAmount(String message) {
        Matcher matcher = AMOUNT_PATTERN.matcher(message);

        if (!matcher.find()) {
            return null;
        }

        return new BigDecimal(matcher.group(1).replace(",", "."));
    }

    private TransactionType identifyType(String message) {
        if (containsAny(message, INCOME_KEYWORDS)) {
            return TransactionType.INCOME;
        }

        if (containsAny(message, EXPENSE_KEYWORDS)) {
            return TransactionType.EXPENSE;
        }

        return TransactionType.EXPENSE;
    }

    private String identifyCategory(String message, TransactionType type) {
        for (Map.Entry<String, List<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            if (containsAny(message, entry.getValue())) {
                return entry.getKey();
            }
        }

        return type == TransactionType.INCOME ? "Salary" : null;
    }

    private String identifyAccount(String message) {
        for (Map.Entry<String, List<String>> entry : ACCOUNT_KEYWORDS.entrySet()) {
            if (containsAny(message, entry.getValue())) {
                return entry.getKey();
            }
        }

        return null;
    }

    private String identifyPaymentMethod(String message) {
        for (Map.Entry<String, List<String>> entry : PAYMENT_METHOD_KEYWORDS.entrySet()) {
            if (containsAny(message, entry.getValue())) {
                return entry.getKey();
            }
        }

        return null;
    }

    private String extractDescription(String message, BigDecimal amount) {
        String description = message;

        if (amount != null) {
            description = description.replaceFirst(Pattern.quote(amount.toPlainString()), " ");
            description = description.replaceFirst(Pattern.quote(amount.toPlainString().replace(".", ",")), " ");
        }

        description = description
                .replaceAll("\\b(spent|paid|bought|purchase|received|earned|got|for|at|on|in|with|by|from|to|the|a|an|usd|dollars|dollar|r\\$|\\$)\\b", " ")
                .replaceAll("\\b(nubank|inter|flash|cash|credit|debit|pix|card|bank)\\b", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (description.isBlank()) {
            return null;
        }

        return description;
    }

    private boolean containsAny(String message, List<String> keywords) {
        return keywords.stream().anyMatch(message::contains);
    }

    private String normalize(String message) {
        String normalized = Normalizer.normalize(message.toLowerCase(), Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }

    private Double calculateConfidence(
            String description,
            BigDecimal amount,
            TransactionType type,
            String categoryName,
            String accountName,
            String paymentMethodName
    ) {
        double confidence = 0;

        if (description != null) {
            confidence += 0.20;
        }

        if (amount != null) {
            confidence += 0.25;
        }

        if (type != null) {
            confidence += 0.15;
        }

        if (categoryName != null) {
            confidence += 0.20;
        }

        if (accountName != null) {
            confidence += 0.15;
        }

        if (paymentMethodName != null) {
            confidence += 0.05;
        }

        return Math.min(confidence, 1.0);
    }
}
