package br.com.leonardo.financebot.exception;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        Integer status,
        String error,
        String message,
        String path,
        List<String> details
) {
}
