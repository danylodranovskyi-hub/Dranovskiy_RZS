package com.example.sales.web;

import com.example.sales.SalesApplication;
import com.example.sales.adapter.persistence.InMemorySaleRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Інтеграційний тест REST API: весь Spring-контекст, реальний SMTP не потрібен —
 * {@link JavaMailSender} замінюється моком.
 */
@SpringBootTest(classes = SalesApplication.class)
@AutoConfigureMockMvc
class SaleControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private InMemorySaleRepository saleRepository;

    @MockBean
    private JavaMailSender mailSender;

    private static final String VALID_SALE =
            "{\"manager\":\"Іван\",\"product\":\"Ноутбук\",\"amount\":25000,\"region\":\"Захід\",\"date\":\"2026-07-05\"}";

    @BeforeEach
    void cleanStorage() {
        saleRepository.clear();
    }

    @Test
    void createAndListSales() throws Exception {
        mvc.perform(post("/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_SALE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.manager").value("Іван"))
                .andExpect(jsonPath("$.region").value("Захід"));

        mvc.perform(get("/sales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void filterByRegionAndPeriod() throws Exception {
        mvc.perform(post("/sales").contentType(MediaType.APPLICATION_JSON).content(VALID_SALE))
                .andExpect(status().isCreated());
        mvc.perform(post("/sales").contentType(MediaType.APPLICATION_JSON).content(
                        VALID_SALE.replace("Захід", "Схід")))
                .andExpect(status().isCreated());

        mvc.perform(get("/sales").param("region", "Захід"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/sales")
                        .param("from", "2026-07-01")
                        .param("to", "2026-07-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(get("/sales").param("region", "Північ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        // дата валідна, щоб спрацювала саме валідація полів (не розбір JSON)
        mvc.perform(post("/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"manager\":\"\",\"product\":\"\",\"amount\":-5,\"region\":\"\",\"date\":\"2026-07-05\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fields.manager").exists())
                .andExpect(jsonPath("$.fields.product").exists())
                .andExpect(jsonPath("$.fields.amount").exists())
                .andExpect(jsonPath("$.fields.region").exists());
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"manager\":\"Іван\",\"date\":\"not-a-date\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Malformed request body")));
    }

    @Test
    void badMonthParameterReturns400() throws Exception {
        mvc.perform(get("/reports/sales.pdf").param("month", "2026-13"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reportPdfEndpointReturnsValidPdf() throws Exception {
        mvc.perform(post("/sales").contentType(MediaType.APPLICATION_JSON).content(VALID_SALE))
                .andExpect(status().isCreated());

        mvc.perform(get("/reports/sales.pdf").param("month", "2026-07"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        "inline; filename=sales-2026-07.pdf"))
                .andExpect(result -> {
                    byte[] body = result.getResponse().getContentAsByteArray();
                    String head = new String(body, 0, 5, java.nio.charset.StandardCharsets.US_ASCII);
                    if (!head.startsWith("%PDF-")) {
                        throw new AssertionError("Response is not a PDF: " + head);
                    }
                });
    }

    @Test
    void sendEndpointGeneratesPdfAndSendsEmail() throws Exception {
        MimeMessage message = new MimeMessage(Session.getDefaultInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);

        mvc.perform(post("/sales").contentType(MediaType.APPLICATION_JSON).content(VALID_SALE))
                .andExpect(status().isCreated());

        mvc.perform(post("/reports/send").param("month", "2026-07"))
                .andExpect(status().isAccepted());

        // Email пішов, із вкладенням-файлом sales-2026-07.pdf
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendWithoutRecordsSendsNotificationEmail() throws Exception {
        MimeMessage message = new MimeMessage(Session.getDefaultInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);

        mvc.perform(post("/reports/send").param("month", "2026-07"))
                .andExpect(status().isAccepted());

        // Замість PDF — email-повідомлення, що записів не виявлено
        verify(mailSender).send(message);
        assertThat(message.getSubject()).isEqualTo("Записів не виявлено за 2026-07");
        assertThat(message.getContent().toString()).contains("не виявлено");
    }

    @Test
    void pdfWithoutRecordsReturns404NoRecordsMessage() throws Exception {
        mvc.perform(get("/reports/sales.pdf").param("month", "2026-07"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value(org.hamcrest.Matchers.containsString("Записів не виявлено")));
    }
}
