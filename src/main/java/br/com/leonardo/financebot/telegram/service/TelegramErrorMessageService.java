package br.com.leonardo.financebot.telegram.service;

import org.springframework.stereotype.Service;

@Service
public class TelegramErrorMessageService {

    public String buildMessage(RuntimeException exception) {
        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            return "I could not process your request. Please try again.";
        }

        if (message.contains("Telegram chat is not linked")) {
            return """
                    Your Telegram account is not linked to a user yet.
                    Generate a code in the API:
                    POST /telegram/link-codes

                    Then send it here:
                    /link CODE
                    """;
        }

        if (message.contains("Message confidence is too low")) {
            return """
                    I could not understand this message with enough confidence.
                    For now, try sending it in a more direct format:
                    grocery 120 nubank
                    uber 25 nubank
                    salary 3000 inter
                    """;
        }

        if (message.contains("Could not identify transaction amount")) {
            return """
                    I could not identify the transaction amount.
                    Try sending it like this:
                    grocery 120 nubank
                    uber 25 nubank
                    salary 3000 inter
                    """;
        }

        if (message.contains("Could not identify transaction description")) {
            return """
                    I could not identify the transaction description.
                    Try sending it like this:
                    grocery 120 nubank
                    uber 25 nubank
                    salary 3000 inter
                    """;
        }

        if (message.contains("Could not identify transaction category")) {
            return """
                    I could not identify the category for this message.
                    Try using words like:
                    grocery, ifood, uber, fuel, salary, netflix
                    """;
        }

        if (message.contains("Could not identify transaction account")) {
            return """
                    I could not identify the transaction account.
                    Include the account name in the message, for example:
                    grocery 120 nubank
                    salary 3000 inter
                    """;
        }

        if (message.contains("Category not found for parsed message")) {
            return """
                    I identified the category, but it does not exist for your user.
                    Create the category before registering this transaction.

                    Example:
                    POST /categories
                    {
                      "name": "Food",
                      "type": "EXPENSE",
                      "userId": 1
                    }
                    """;
        }

        if (message.contains("Account not found for parsed message")) {
            return """
                    I identified the account, but it does not exist for your user.
                    Create the account before registering this transaction.

                    Example:
                    POST /accounts
                    {
                      "name": "Nubank",
                      "initialBalance": 1000.00,
                      "userId": 1
                    }
                    """;
        }

        if (message.contains("Payment method not found")) {
            return """
                    I could not find a payment method for this account.
                    Create a payment method before registering this transaction.

                    Example:
                    POST /payment-methods
                    {
                      "name": "Nubank Credit",
                      "type": "CREDIT_CARD",
                      "accountId": 1,
                      "userId": 1
                    }
                    """;
        }

        if (message.contains("Invalid link code")) {
            return "Invalid link code. Generate a new code at POST /telegram/link-codes.";
        }

        if (message.contains("Link code expired")) {
            return "Link code expired. Generate a new code at POST /telegram/link-codes.";
        }

        if (message.contains("Link code already used")) {
            return "This link code has already been used. Generate a new code at POST /telegram/link-codes.";
        }

        return "I could not process this: " + message;
    }
}
