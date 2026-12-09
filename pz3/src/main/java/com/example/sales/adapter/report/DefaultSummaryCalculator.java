package com.example.sales.adapter.report;

import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import com.example.sales.port.SummaryCalculator;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Підрахунок підсумків продажів: загальна сума + розбивка по регіонах і менеджерах.
 * Чиста функція без побічних ефектів.
 */
// Відповідає за: підрахунок загальної суми та розбивки по регіонах/менеджерах.
@Component
public class DefaultSummaryCalculator implements SummaryCalculator {

    @Override
    public SalesSummary calculate(List<Sale> sales) {
        BigDecimal total = sales.stream()
                .map(Sale::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> byRegion = groupBy(sales, Sale::region);
        Map<String, BigDecimal> byManager = groupBy(sales, Sale::manager);

        return new SalesSummary(total, byRegion, byManager, sales.size());
    }

    private Map<String, BigDecimal> groupBy(List<Sale> sales, java.util.function.Function<Sale, String> key) {
        return sales.stream().collect(Collectors.groupingBy(
                key,
                Collectors.reducing(BigDecimal.ZERO, Sale::amount, BigDecimal::add)));
    }
}
