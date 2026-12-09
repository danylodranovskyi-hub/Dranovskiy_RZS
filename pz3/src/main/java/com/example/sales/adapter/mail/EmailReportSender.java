package com.example.sales.adapter.mail;

import com.example.sales.domain.ReportData;
import com.example.sales.port.ReportSender;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;

/**
 * Розсилка звіту email-ом: PDF додається вкладенням (multipart).
 * Реалізує порт {@link ReportSender}.
 */
// Відповідає за: надсилання звіту email-ом із PDF-вкладенням (SMTP).
@Component
public class EmailReportSender implements ReportSender {

    private final JavaMailSender mailSender;
    private final List<String> recipients;
    private final String from;

    public EmailReportSender(JavaMailSender mailSender,
                             @Value("${report.recipients}") List<String> recipients,
                             @Value("${spring.mail.username:}") String from) {
        this.mailSender = mailSender;
        this.recipients = recipients;
        this.from = from;
    }

    @Override
    public void send(ReportData data, byte[] document, String filename) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8"); // true = multipart
            if (from != null && !from.isBlank()) {
                helper.setFrom(from);
            }
            helper.setTo(recipients.toArray(new String[0]));
            helper.setSubject("Звіт про продажі за " + data.period());
            helper.setText("Добрий день!\nУ вкладенні — звіт про продажі за " + data.period() + ".");
            helper.addAttachment(filename, new ByteArrayResource(document));
            mailSender.send(message);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to send report email for " + data.period(), e);
        }
    }

    @Override
    public void sendNoDataNotification(YearMonth period) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            if (from != null && !from.isBlank()) {
                helper.setFrom(from);
            }
            helper.setTo(recipients.toArray(new String[0]));
            helper.setSubject("Записів не виявлено за " + period);
            helper.setText("Добрий день!\nЗа період " + period + " записів не виявлено, звіт не сформовано.");
            mailSender.send(message);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to send no-data notification email for " + period, e);
        }
    }
}
