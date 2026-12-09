package com.example.sales.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Чиста доменна модель продажу (record — імутабельна).
 *
 * @param id      унікальний ідентифікатор, присвоюється сховищем
 * @param manager менеджер, що зробив продаж
 * @param product назва товару
 * @param amount  сума продажу
 * @param region  регіон
 * @param date    дата продажу
 */
// Відповідає за: доменну модель продажу (менеджер, товар, сума, дата, регіон).
public record Sale(
        Long id,
        String manager,
        String product,
        BigDecimal amount,
        String region,
        LocalDate date) {
}
