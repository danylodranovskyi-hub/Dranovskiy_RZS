package com.example.sales.adapter.report;

import com.example.sales.domain.ReportData;
import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import com.example.sales.port.ReportGenerator;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Генерація PDF-звіту через OpenPDF (форк iText 4, ліцензія LGPL/MPL).
 *
 * <p>Чому OpenPDF, а не альтернативи:
 * <ul>
 *   <li>iText 7 — AGPL (не вільна для комерції);</li>
 *   <li>Apache PDFBox — безкоштовний, але не має зручних {@code PdfPTable}, стилів і шрифтів-зручностей;</li>
 *   <li>HTML→PDF (openhtmltopdf + Thymeleaf) — тягне зайві залежності для простого табличного звіту.</li>
 * </ul>
 *
 * <p>Клас навмисно незалежний від Spring: отримує шрифт як {@code byte[]} у конструкторі
 * (без {@code @Value} і {@code Resource}), тому легко тестується без контексту —
 * Spring-«проводка» винесена в {@link ReportGeneratorConfig}.
 *
 * <p><b>Кирилиця.</b> Стандартні PDF-шрифти не малюють кирилицю (виходять «квадратики»).
 * Рішення: вбудувати TTF-шрифт (DejaVu Sans) із кодуванням {@code BaseFont.IDENTITY_H}.
 * Комбінація {@code IDENTITY_H} + {@code EMBEDDED} + TTF з кирилицею дає читабельний текст.
 */
// Відповідає за: генерацію PDF-звіту з кирилицею (OpenPDF + вбудований TTF-шрифт).
public class OpenPdfReportGenerator implements ReportGenerator {

    private static final Color HEADER_BG = new Color(238, 238, 238);
    private static final Color BAR_COLOR = new Color(52, 120, 200);
    private static final int BAR_MAX_WIDTH_BLOCKS = 40;

    private final byte[] cyrillicTtf;

    /**
     * @param cyrillicTtf байти TTF-шрифту, що підтримує кирилицю (DejaVu Sans, Liberation тощо)
     */
    public OpenPdfReportGenerator(byte[] cyrillicTtf) {
        if (cyrillicTtf == null || cyrillicTtf.length == 0) {
            throw new IllegalArgumentException("Cyrillic TTF font must not be empty");
        }
        this.cyrillicTtf = cyrillicTtf.clone();
    }

    @Override
    public String contentType() {
        return "application/pdf";
    }

    @Override
    public String fileExtension() {
        return "pdf";
    }

    @Override
    public byte[] generate(ReportData data) {
        try {
            return render(data);
        } catch (DocumentException e) {
            throw new ReportGenerationException("Failed to build PDF report for " + data.period(), e);
        }
    }

    private byte[] render(ReportData data) throws DocumentException {
        BaseFont base = cyrillicFont();
        Font title = new Font(base, 18, Font.BOLD);
        Font heading = new Font(base, 13, Font.BOLD);
        Font body = new Font(base, 11);
        Font small = new Font(base, 9);

        SalesSummary summary = data.summary();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 50, 40);
        PdfWriter.getInstance(doc, out);
        doc.open();

        doc.add(new Paragraph("Звіт про продажі", title));
        doc.add(new Paragraph("Період: " + data.period(), body));
        doc.add(new Paragraph("Кількість продажів: " + summary.count(), body));
        doc.add(new Paragraph("Загальна сума: " + summary.total() + " грн", heading));
        doc.add(Chunk.NEWLINE);

        doc.add(new Paragraph("Деталі продажів", heading));
        doc.add(salesTable(data.sales(), heading, body));
        doc.add(Chunk.NEWLINE);

        breakdown(doc, "Підсумок по регіонах", summary.byRegion(), heading, body);
        breakdown(doc, "Топ-менеджери", summary.byManager(), heading, body);

        if (!summary.byRegion().isEmpty()) {
            doc.add(new Paragraph("Діаграма продажів по регіонах", heading));
            doc.add(barChart(summary.byRegion(), body, small));
        }

        doc.close();
        return out.toByteArray();
    }

    /**
     * Вбудовує TTF-шрифт із кирилицею.
     * Без {@code IDENTITY_H} кирилиця відображається як «квадратики».
     */
    private BaseFont cyrillicFont() {
        try {
            return BaseFont.createFont(
                    "cyrillic-font.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                    true, cyrillicTtf, null);
        } catch (Exception e) {
            throw new ReportGenerationException("Failed to load cyrillic TTF font", e);
        }
    }

    private PdfPTable salesTable(List<Sale> sales, Font headerFont, Font cellFont) {
        PdfPTable table = new PdfPTable(new float[]{2, 3, 3, 2, 2});
        table.setWidthPercentage(100);
        for (String header : List.of("Дата", "Менеджер", "Товар", "Регіон", "Сума, грн")) {
            PdfPCell cell = headerCell(header, headerFont);
            cell.setBackgroundColor(HEADER_BG);
            table.addCell(cell);
        }
        for (Sale s : sales) {
            table.addCell(dataCell(s.date().toString(), cellFont));
            table.addCell(dataCell(s.manager(), cellFont));
            table.addCell(dataCell(s.product(), cellFont));
            table.addCell(dataCell(s.region(), cellFont));
            table.addCell(dataCell(s.amount().toPlainString(), cellFont));
        }
        return table;
    }

    private PdfPCell headerCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5f);
        return cell;
    }

    private PdfPCell dataCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(4f);
        return cell;
    }

    private void breakdown(Document doc, String title, Map<String, BigDecimal> values,
                           Font heading, Font body) throws DocumentException {
        doc.add(new Paragraph(title, heading));
        values.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .forEach(e -> addParagraph(doc, "• " + e.getKey() + ": " + e.getValue() + " грн", body));
        doc.add(Chunk.NEWLINE);
    }

    /** Стовпчикова діаграма по регіонах (бонусне завдання). */
    private PdfPTable barChart(Map<String, BigDecimal> byRegion, Font labelFont, Font valueFont) {
        PdfPTable chart = new PdfPTable(new float[]{3, 7});
        chart.setWidthPercentage(100);

        BigDecimal max = byRegion.values().stream()
                .max(Comparator.naturalOrder())
                .filter(v -> v.signum() > 0)
                .orElse(BigDecimal.ONE);

        byRegion.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .forEach(e -> {
                    chart.addCell(dataCell(e.getKey(), labelFont));

                    int blocks = e.getValue()
                            .multiply(BigDecimal.valueOf(BAR_MAX_WIDTH_BLOCKS))
                            .divide(max, 0, RoundingMode.HALF_UP)
                            .intValue();
                    blocks = Math.max(blocks, 1);

                    PdfPTable inner = new PdfPTable(1);
                    inner.setWidthPercentage(Math.max(5, blocks * 100 / BAR_MAX_WIDTH_BLOCKS));

                    PdfPCell bar = new PdfPCell(new Phrase(" " + e.getValue() + " грн", valueFont));
                    bar.setBackgroundColor(BAR_COLOR);
                    bar.setBorder(0);
                    bar.setPadding(3f);
                    bar.setHorizontalAlignment(Element.ALIGN_LEFT);
                    inner.addCell(bar);

                    PdfPCell wrapper = new PdfPCell(inner);
                    wrapper.setBorder(0);
                    wrapper.setPadding(2f);
                    chart.addCell(wrapper);
                });
        return chart;
    }

    private void addParagraph(Document doc, String text, Font font) {
        try {
            doc.add(new Paragraph(text, font));
        } catch (DocumentException e) {
            throw new ReportGenerationException("Failed to add paragraph to PDF", e);
        }
    }
}
