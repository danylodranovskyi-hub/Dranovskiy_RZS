package com.example.sales.port;

import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;

import java.util.List;

/**
 * Обчислення підсумків (загальна сума, розбивка по регіонах/менеджерах).
 */
// Відповідає за: контракт підрахунку підсумків продажів.
public interface SummaryCalculator {

    SalesSummary calculate(List<Sale> sales);
}
