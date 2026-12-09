package com.example.sales.domain;

import java.time.YearMonth;
import java.util.List;

/**
 * Зібрані дані для одного звіту: період + продажі за період + підсумки.
 *
 * @param period  місяць, за який формується звіт
 * @param sales   продажі за період
 * @param summary заздалегідь обчислені підсумки
 */
// Відповідає за: дані одного звіту (період + продажі + підсумки).
public record ReportData(
        YearMonth period,
        List<Sale> sales,
        SalesSummary summary) {
}
