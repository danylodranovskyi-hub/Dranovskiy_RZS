package com.example.sales.application;

import com.example.sales.domain.ReportData;
import com.example.sales.domain.Sale;
import com.example.sales.domain.SalesSummary;
import com.example.sales.port.ReportGenerator;
import com.example.sales.port.ReportSender;
import com.example.sales.port.ReportService;
import com.example.sales.port.SaleRepository;
import com.example.sales.port.SummaryCalculator;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

/**
 * Оркестратор звітування: сховище → підсумки → генерація → розсилка.
 * Залежить лише від портів, тому конкретні реалізації підмінюються без змін тут.
 */
// Відповідає за: оркестрацію звіту — сховище → підсумки → генерація → розсилка.
@Service
public class DefaultReportService implements ReportService {

    private final SaleRepository saleRepository;
    private final SummaryCalculator summaryCalculator;
    private final ReportGenerator reportGenerator;
    private final ReportSender reportSender;

    public DefaultReportService(SaleRepository saleRepository,
                                SummaryCalculator summaryCalculator,
                                ReportGenerator reportGenerator,
                                ReportSender reportSender) {
        this.saleRepository = saleRepository;
        this.summaryCalculator = summaryCalculator;
        this.reportGenerator = reportGenerator;
        this.reportSender = reportSender;
    }

    @Override
    public ReportData collect(YearMonth period) {
        List<Sale> sales = saleRepository.findByMonth(period.getYear(), period.getMonthValue());
        if (sales.isEmpty()) {
            throw new NoSalesFoundException(period);
        }
        SalesSummary summary = summaryCalculator.calculate(sales);
        return new ReportData(period, sales, summary);
    }

    @Override
    public byte[] generate(YearMonth period) {
        return reportGenerator.generate(collect(period));
    }

    @Override
    public void generateAndSend(YearMonth period) {
        ReportData data;
        try {
            data = collect(period);
        } catch (NoSalesFoundException e) {
            reportSender.sendNoDataNotification(period);
            return;
        }
        byte[] document = reportGenerator.generate(data);
        String filename = "sales-" + period + "." + reportGenerator.fileExtension();
        reportSender.send(data, document, filename);
    }
}
