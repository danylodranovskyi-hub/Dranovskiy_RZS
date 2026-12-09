package com.example.sales.web;

import com.example.sales.domain.Sale;
import com.example.sales.port.SaleRepository;
import com.example.sales.web.dto.CreateSaleRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * REST API продажів. Тонкий контролер: вся робота делегується порту
 * {@link SaleRepository}, бізнес-логіки тут немає.
 */
// Відповідає за: REST API продажів — POST/GET /sales із фільтрами за регіоном/періодом.
@RestController
@RequestMapping("/sales")
public class SaleController {

    private final SaleRepository saleRepository;

    public SaleController(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    /** Додати продаж → 201 Created. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sale add(@Valid @RequestBody CreateSaleRequest request) {
        return saleRepository.add(new Sale(
                null,
                request.manager(),
                request.product(),
                request.amount(),
                request.region(),
                request.date()));
    }

    /**
     * Список продажів із необов'язковими фільтрами:
     * {@code ?region=Захід&from=2026-07-01&to=2026-07-31}.
     */
    @GetMapping
    public List<Sale> list(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return saleRepository.findAll().stream()
                .filter(s -> region == null || s.region().equals(region))
                .filter(s -> from == null || !s.date().isBefore(from))
                .filter(s -> to == null || !s.date().isAfter(to))
                .toList();
    }
}
