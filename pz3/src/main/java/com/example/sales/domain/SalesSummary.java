package com.example.sales.domain;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Підсумки по набору продажів: загальна сума, розбивка по регіонах і менеджерах.
 *
 * @param total     загальна сума всіх продажів
 * @param byRegion  сума по кожному регіону
 * @param byManager сума по кожному менеджеру
 * @param count     кількість продажів
 */
// Відповідає за: підсумки продажів (загальна сума, розбивка по регіонах і менеджерах).
public record SalesSummary(
        BigDecimal total,
        Map<String, BigDecimal> byRegion,
        Map<String, BigDecimal> byManager,
        int count) {
}
