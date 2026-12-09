package com.example.sales.adapter.report;

import com.example.sales.port.ReportGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Spring-конфігурація: читає TTF-шрифт із ресурсів і «збирає» {@link OpenPdfReportGenerator}.
 * Сам генератор лишається без Spring-анотацій — цей клас лише надає йому залежності.
 */
// Відповідає за: Spring-«проводку» — читає TTF-шрифт і створює бін генератора PDF.
@Configuration
public class ReportGeneratorConfig {

    @Bean
    public ReportGenerator pdfReportGenerator(@Value("${report.font-path}") Resource fontResource) {
        try (var in = fontResource.getInputStream()) {
            byte[] ttf = in.readAllBytes();
            return new OpenPdfReportGenerator(ttf);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Cannot load cyrillic font from " + fontResource + " (report.font-path)", e);
        }
    }
}
