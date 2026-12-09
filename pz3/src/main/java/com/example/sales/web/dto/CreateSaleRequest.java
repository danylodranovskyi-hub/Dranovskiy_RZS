package com.example.sales.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Тіло запиту POST /sales. Усі поля валідуються при розпаковуванні тіла.
 */
// Відповідає за: вхідні дані POST /sales та їхню валідацію (анотації-обмеження).
public record CreateSaleRequest(
        @NotBlank(message = "manager is required") String manager,
        @NotBlank(message = "product is required") String product,
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be positive") BigDecimal amount,
        @NotBlank(message = "region is required") String region,
        @NotNull(message = "date is required") LocalDate date) {
}
