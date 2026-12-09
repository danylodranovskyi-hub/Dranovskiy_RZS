package com.example.sales.adapter.report;

/**
 * Помилка генерації звіту — обгортає будь-які проблеми (PDF-бібліотека, шрифт тощо).
 */
// Відповідає за: помилку генерації звіту (обгортка над проблемами PDF/шрифту).
public class ReportGenerationException extends RuntimeException {

    public ReportGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
