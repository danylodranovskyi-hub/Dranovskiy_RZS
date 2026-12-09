package com.example.sales.adapter.report;

import com.example.sales.domain.ReportData;
import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import com.example.sales.port.SummaryCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Генератор тестується БЕЗ Spring-контексту: шрифт читається як байти,
 * а генератор створюється напряму.
 */
class OpenPdfReportGeneratorTest {

    private final SummaryCalculator calculator = new DefaultSummaryCalculator();

    private byte[] loadFont() throws Exception {
        try (var in = getClass().getResourceAsStream("/fonts/DejaVuSans.ttf")) {
            assertThat(in).as("font resource exists").isNotNull();
            return in.readAllBytes();
        }
    }

    private ReportData sampleData() {
        List<Sale> sales = List.of(
                new Sale(1L, "Іван", "Ноутбук", new BigDecimal("25000"), "Захід",
                        LocalDate.of(2026, 9, 3)),
                new Sale(2L, "Марія", "Монітор", new BigDecimal("8000"), "Схід",
                        LocalDate.of(2026, 9, 10)),
                new Sale(3L, "Іван", "Клавіатура", new BigDecimal("1500"), "Захід",
                        LocalDate.of(2026, 9, 21)));
        return new ReportData(YearMonth.of(2026, 9), sales, calculator.calculate(sales));
    }

    @Test
    void generatesValidPdfWithCyrillic() throws Exception {
        OpenPdfReportGenerator generator = new OpenPdfReportGenerator(loadFont());

        byte[] pdf = generator.generate(sampleData());

        // PDF не порожній і починається з магічного заголовка %PDF-
        assertThat(pdf).isNotEmpty();
        String head = new String(pdf, 0, 8, StandardCharsets.US_ASCII);
        assertThat(head).startsWith("%PDF-");

        // Кирилиця працює, бо в PDF-структуру вбудований шрифт DejaVuSans
        // (у сирих байтах тексту немає — він у стиснутих потоках, але шрифт видно)
        String ascii = new String(pdf, StandardCharsets.ISO_8859_1);
        assertThat(ascii).contains("DejaVuSans");
        assertThat(ascii).contains("Identity-H");
    }

    @Test
    void savesSamplePdfToTargetForVisualCheck() throws Exception {
        OpenPdfReportGenerator generator = new OpenPdfReportGenerator(loadFont());

        byte[] pdf = generator.generate(sampleData());
        Path target = Path.of("target", "sample-sales-2026-09.pdf");
        Files.createDirectories(target.getParent());
        Files.write(target, pdf);

        System.out.println("PDF saved to: " + target.toAbsolutePath());
        assertThat(target).exists();
    }

    @Test
    void rejectsEmptyFont() {
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new OpenPdfReportGenerator(new byte[0]));
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new OpenPdfReportGenerator(null));
    }
}
