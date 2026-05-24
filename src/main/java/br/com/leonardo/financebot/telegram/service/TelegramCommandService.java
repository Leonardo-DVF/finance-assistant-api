package br.com.leonardo.financebot.telegram.service;

import br.com.leonardo.financebot.account.model.Account;
import br.com.leonardo.financebot.account.repository.AccountRepository;
import br.com.leonardo.financebot.transaction.enums.TransactionType;
import br.com.leonardo.financebot.transaction.model.Transaction;
import br.com.leonardo.financebot.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TelegramCommandService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TelegramUserLinkService telegramUserLinkService;

    @Transactional(readOnly = true)
    public String getBalanceMessage(Long chatId) {
        Long userId = telegramUserLinkService.findUserIdByChatId(chatId);
        List<Account> accounts = accountRepository.findByUserId(userId);

        if (accounts.isEmpty()) {
            return "No accounts found for this user.";
        }

        BigDecimal total = accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        StringBuilder message = new StringBuilder("Balances:\n");

        for (Account account : accounts) {
            message.append("- ")
                    .append(account.getName())
                    .append(": ")
                    .append(formatCurrency(account.getBalance()))
                    .append("\n");
        }

        message.append("\nTotal: ").append(formatCurrency(total));

        return message.toString();
    }

    @Transactional(readOnly = true)
    public String getTransactionsMessage(Long chatId) {
        Long userId = telegramUserLinkService.findUserIdByChatId(chatId);
        List<Transaction> transactions = transactionRepository.findTop5ByUserIdOrderByTransactionDateDescIdDesc(userId);

        if (transactions.isEmpty()) {
            return "No transactions found for this user.";
        }

        StringBuilder message = new StringBuilder("Latest transactions:\n");

        for (Transaction transaction : transactions) {
            message.append("- ")
                    .append(transaction.getTransactionDate())
                    .append(" | ")
                    .append(transaction.getType())
                    .append(" | ")
                    .append(transaction.getDescription())
                    .append(" | ")
                    .append(formatCurrency(transaction.getAmount()))
                    .append(" | ")
                    .append(transaction.getAccount().getName())
                    .append("\n");
        }

        return message.toString();
    }

    @Transactional(readOnly = true)
    public String getMonthlySummaryMessage(Long chatId) {
        YearMonth currentMonth = YearMonth.now();

        return getMonthlySummaryMessage(chatId, currentMonth.getMonthValue(), currentMonth.getYear());
    }

    @Transactional(readOnly = true)
    public String getMonthlySummaryMessage(Long chatId, Integer month, Integer year) {
        validateMonthAndYear(month, year);

        Long userId = telegramUserLinkService.findUserIdByChatId(chatId);
        YearMonth selectedMonth = YearMonth.of(year, month);
        LocalDate startDate = selectedMonth.atDay(1);
        LocalDate endDate = selectedMonth.atEndOfMonth();

        List<Transaction> transactions = transactionRepository
                .findByUserIdAndTransactionDateBetweenOrderByTransactionDateDescIdDesc(userId, startDate, endDate);

        if (transactions.isEmpty()) {
            return "No transactions found for " + month + "/" + year + ".";
        }

        BigDecimal incomeTotal = sumByType(transactions, TransactionType.INCOME);
        BigDecimal expenseTotal = sumByType(transactions, TransactionType.EXPENSE);
        BigDecimal monthBalance = incomeTotal.subtract(expenseTotal);
        Map<String, BigDecimal> expensesByCategory = groupExpensesByCategory(transactions);

        StringBuilder message = new StringBuilder();
        message.append("Summary for ")
                .append(selectedMonth.getMonthValue())
                .append("/")
                .append(selectedMonth.getYear())
                .append("\n\n")
                .append("Income: ")
                .append(formatCurrency(incomeTotal))
                .append("\n")
                .append("Expenses: ")
                .append(formatCurrency(expenseTotal))
                .append("\n")
                .append("Month balance: ")
                .append(formatCurrency(monthBalance));

        if (!expensesByCategory.isEmpty()) {
            message.append("\n\nExpenses by category:\n");
            expensesByCategory.forEach((category, amount) -> message
                    .append("- ")
                    .append(category)
                    .append(": ")
                    .append(formatCurrency(amount))
                    .append("\n"));
        }

        return message.toString();
    }

    public String getHelpMessage() {
        return """
                Available commands:
                /help - shows this list
                /balance - shows account balances
                /transactions - shows the latest 5 transactions
                /summary - shows the current month summary
                /summary MONTH YEAR - shows the selected month summary
                /link CODE - links your Telegram account to a user

                Transaction examples:
                grocery 120 nubank
                uber 25 nubank
                salary 3000 inter
                """;
    }

    private String formatCurrency(BigDecimal value) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        return formatter.format(value);
    }

    private BigDecimal sumByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> groupExpensesByCategory(List<Transaction> transactions) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    private void validateMonthAndYear(Integer month, Integer year) {
        if (month == null || month < 1 || month > 12) {
            throw new RuntimeException("Month must be between 1 and 12");
        }

        if (year == null || year < 1900) {
            throw new RuntimeException("Year must be greater than or equal to 1900");
        }
    }
}
