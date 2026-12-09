package com.example.sales.port;

import com.example.sales.domain.ReportData;

/**
 * Генератор документа-звіту (PDF, Excel тощо).
 * Конкретний формат залежить від реалізації.
 */
// Відповідає за: контракт генерації документа-звіту (PDF тощо).
public interface ReportGenerator {

    /** Згенерувати звіт як байти документа. */
    byte[] generate(ReportData data);

    /** MIME-тип документа, напр. application/pdf. */
    String contentType();

    /** Розширення файлу, напр. pdf. */
    String fileExtension();
}
