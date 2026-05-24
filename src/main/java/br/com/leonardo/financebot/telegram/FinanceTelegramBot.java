package br.com.leonardo.financebot.telegram;

import br.com.leonardo.financebot.message.dto.ParseMessageRequestDTO;
import br.com.leonardo.financebot.message.dto.ProcessedMessageResponseDTO;
import br.com.leonardo.financebot.message.service.MessageProcessorService;
import br.com.leonardo.financebot.telegram.dto.TelegramUserLinkResultDTO;
import br.com.leonardo.financebot.telegram.service.TelegramCommandService;
import br.com.leonardo.financebot.telegram.service.TelegramErrorMessageService;
import br.com.leonardo.financebot.telegram.service.TelegramUserLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(prefix = "telegram.bot", name = "enabled", havingValue = "true")
public class FinanceTelegramBot extends TelegramLongPollingBot {

    private static final String START_MESSAGE = """
            Finance Bot is active.
            To link your Telegram account to a user, generate a code in the API and send:
            /link CODE

            Send a message like:
            grocery 120 nubank
            uber 25 nubank
            salary 3000 inter

            To see the commands, send /help.
            """;

    private final TelegramBotProperties properties;
    private final MessageProcessorService messageProcessorService;
    private final TelegramUserLinkService telegramUserLinkService;
    private final TelegramCommandService telegramCommandService;
    private final TelegramErrorMessageService telegramErrorMessageService;

    @Override
    public String getBotUsername() {
        return properties.getUsername();
    }

    @Override
    public String getBotToken() {
        return properties.getToken();
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            log.info("Ignoring Telegram update without text message");
            return;
        }

        Long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText();
        String telegramUsername = update.getMessage().getFrom().getUserName();

        log.info("Received Telegram message. chatId={}, command={}, messageLength={}", chatId, extractCommand(text), text.length());

        if (text.startsWith("/start")) {
            sendText(chatId, START_MESSAGE);
            return;
        }

        if (text.startsWith("/help")) {
            sendText(chatId, telegramCommandService.getHelpMessage());
            return;
        }

        if (text.startsWith("/link")) {
            handleLinkCommand(chatId, telegramUsername, text);
            return;
        }

        if (text.startsWith("/balance")) {
            handleBalanceCommand(chatId);
            return;
        }

        if (text.startsWith("/transactions")) {
            handleTransactionsCommand(chatId);
            return;
        }

        if (text.startsWith("/summary")) {
            handleSummaryCommand(chatId, text);
            return;
        }

        if (isBotNotConfigured()) {
            sendText(chatId, "Bot is not configured. Check TELEGRAM_BOT_USERNAME, TELEGRAM_BOT_TOKEN and TELEGRAM_DEFAULT_USER_ID.");
            return;
        }

        try {
            Long userId = telegramUserLinkService.findUserIdByChatId(chatId);
            ProcessedMessageResponseDTO response = messageProcessorService.process(
                    new ParseMessageRequestDTO(userId, text)
            );

            sendText(chatId, response.message());
        } catch (RuntimeException exception) {
            log.error("Could not process Telegram message", exception);
            sendText(chatId, telegramErrorMessageService.buildMessage(exception));
        }
    }

    private boolean isBotNotConfigured() {
        return properties.getDefaultUserId() == null
                || properties.getUsername() == null
                || properties.getUsername().isBlank()
                || properties.getToken() == null
                || properties.getToken().isBlank();
    }

    private String extractCommand(String text) {
        if (!text.startsWith("/")) {
            return "message";
        }

        return text.trim().split("\\s+")[0];
    }

    private void handleLinkCommand(Long chatId, String telegramUsername, String text) {
        try {
            String code = extractCodeFromLinkCommand(text);
            TelegramUserLinkResultDTO link = telegramUserLinkService.linkByCode(chatId, telegramUsername, code);

            sendText(chatId, "Telegram linked to user " + link.userName() + " successfully.");
        } catch (RuntimeException exception) {
            log.error("Could not link Telegram chat", exception);
            sendText(chatId, telegramErrorMessageService.buildMessage(exception));
        }
    }

    private String extractCodeFromLinkCommand(String text) {
        String[] parts = text.trim().split("\\s+");

        if (parts.length != 2) {
            throw new RuntimeException("Use the format /link CODE. Example: /link 839214");
        }

        return parts[1];
    }

    private void handleBalanceCommand(Long chatId) {
        try {
            sendText(chatId, telegramCommandService.getBalanceMessage(chatId));
        } catch (RuntimeException exception) {
            log.error("Could not get balance", exception);
            sendText(chatId, telegramErrorMessageService.buildMessage(exception));
        }
    }

    private void handleTransactionsCommand(Long chatId) {
        try {
            sendText(chatId, telegramCommandService.getTransactionsMessage(chatId));
        } catch (RuntimeException exception) {
            log.error("Could not get transactions", exception);
            sendText(chatId, telegramErrorMessageService.buildMessage(exception));
        }
    }

    private void handleSummaryCommand(Long chatId, String text) {
        try {
            SummaryCommandArguments arguments = extractSummaryCommandArguments(text);

            if (arguments.hasPeriod()) {
                sendText(chatId, telegramCommandService.getMonthlySummaryMessage(chatId, arguments.month(), arguments.year()));
                return;
            }

            sendText(chatId, telegramCommandService.getMonthlySummaryMessage(chatId));
        } catch (RuntimeException exception) {
            log.error("Could not get monthly summary", exception);
            sendText(chatId, telegramErrorMessageService.buildMessage(exception));
        }
    }

    private SummaryCommandArguments extractSummaryCommandArguments(String text) {
        String[] parts = text.trim().split("\\s+");

        if (parts.length == 1) {
            return new SummaryCommandArguments(null, null);
        }

        if (parts.length != 3) {
            throw new RuntimeException("Use /summary or /summary MONTH YEAR. Example: /summary 5 2026");
        }

        try {
            return new SummaryCommandArguments(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException exception) {
            throw new RuntimeException("Month and year must be numeric. Example: /summary 5 2026");
        }
    }

    private record SummaryCommandArguments(Integer month, Integer year) {

        private boolean hasPeriod() {
            return month != null && year != null;
        }
    }

    private void sendText(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();

        try {
            execute(message);
            log.info("Sent Telegram message. chatId={}", chatId);
        } catch (TelegramApiException exception) {
            log.error("Could not send Telegram message", exception);
            throw new RuntimeException("Could not send Telegram message", exception);
        }
    }
}
