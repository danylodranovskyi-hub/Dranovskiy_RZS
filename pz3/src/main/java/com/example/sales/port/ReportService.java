package com.example.sales.port;

import com.example.sales.domain.ReportData;

import java.time.YearMonth;

/**
 * Фасад звітування: зібрати дані → згенерувати документ → розіслати.
 * Не знає нічого про конкретні реалізації — лише порти.
 */
// Відповідає за: фасад звітування — зібрати дані, згенерувати, розіслати.
public interface ReportService {

    /** Зібрати дані (продажі + підсумки) за місяць. */
    ReportData collect(YearMonth period);

    /** Згенерувати документ-звіт за місяць. */
    byte[] generate(YearMonth period);

    /** Згенерувати звіт і надіслати його отримувачам. Якщо записів немає — надсилається email-повідомлення про це. */
    void generateAndSend(YearMonth period);
}
