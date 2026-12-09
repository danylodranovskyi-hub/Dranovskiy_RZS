package com.example.sales.port;

import com.example.sales.domain.ReportData;

import java.time.YearMonth;

/**
 * Доставка звіту отримувачам (напр. email-розсилка).
 */
// Відповідає за: контракт доставки звіту отримувачам (email-розсилка).
public interface ReportSender {

    /**
     * Надіслати згенерований документ.
     *
     * @param data     дані звіту (період — для теми листа)
     * @param document байти документа
     * @param filename ім'я файлу-вкладення
     */
    void send(ReportData data, byte[] document, String filename);

    /**
     * Надіслати email-повідомлення про відсутність записів за період (без PDF-вкладення).
     *
     * @param period період, за який не виявлено записів
     */
    void sendNoDataNotification(YearMonth period);
}
