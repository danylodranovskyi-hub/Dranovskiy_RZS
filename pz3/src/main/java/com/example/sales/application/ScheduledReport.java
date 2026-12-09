package com.example.sales.application;

import com.example.sales.port.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

/**
 * Автоматична щомісячна розсилка звіту.
 * <p>Cron задається конфігом {@code report.cron}: 1-го числа кожного місяця формується
 * та розсилається звіт за <b>попередній</b> місяць.
 */
// Відповідає за: щомісячну авторозсилку звіту за cron (за попередній місяць).
@Component
public class ScheduledReport {

    private static final Logger log = LoggerFactory.getLogger(ScheduledReport.class);

    private final ReportService reportService;

    public ScheduledReport(ReportService reportService) {
        this.reportService = reportService;
    }

    @Scheduled(cron = "${report.cron}")
    public void sendMonthlyReport() {
        YearMonth previousMonth = YearMonth.now().minusMonths(1);
        try {
            reportService.generateAndSend(previousMonth);
            log.info("Monthly sales report for {} sent successfully", previousMonth);
        } catch (Exception e) {
            log.error("Failed to send monthly sales report for {}", previousMonth, e);
        }
    }
}
