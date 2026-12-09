package com.example.sales.adapter.report;

import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultSummaryCalculatorTest {

    private final DefaultSummaryCalculator calculator = new DefaultSummaryCalculator();

    private Sale sale(String manager, String region, String amount) {
        return new Sale(null, manager, "Товар", new BigDecimal(amount), region, LocalDate.of(2026, 7, 5));
    }

    @Test
    void calculatesTotalAndCount() {
        List<Sale> sales = List.of(
                sale("Іван", "Захід", "25000"),
                sale("Марія", "Схід", "30000"),
                sale("Іван", "Захід", "5000"));

        SalesSummary summary = calculator.calculate(sales);

        assertThat(summary.count()).isEqualTo(3);
        assertThat(summary.total()).isEqualByComparingTo("60000");
    }

    @Test
    void calculatesBreakdownByRegionAndManager() {
        List<Sale> sales = List.of(
                sale("Іван", "Захід", "25000"),
                sale("Марія", "Схід", "30000"),
                sale("Іван", "Захід", "5000"));

        SalesSummary summary = calculator.calculate(sales);

        assertThat(summary.byRegion())
                .containsEntry("Захід", new BigDecimal("30000"))
                .containsEntry("Схід", new BigDecimal("30000"));
        assertThat(summary.byManager())
                .containsEntry("Іван", new BigDecimal("30000"))
                .containsEntry("Марія", new BigDecimal("30000"));
    }

    @Test
    void emptySalesGiveZeroSummary() {
        SalesSummary summary = calculator.calculate(List.of());

        assertThat(summary.count()).isZero();
        assertThat(summary.total()).isEqualByComparingTo("0");
        assertThat(summary.byRegion()).isEmpty();
        assertThat(summary.byManager()).isEmpty();
    }
}
