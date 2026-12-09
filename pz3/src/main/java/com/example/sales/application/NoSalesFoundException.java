package com.example.sales.application;

import java.time.YearMonth;

/**
 * Немає жодного запису продажів за період — формувати чи надсилати звіт нема з чого.
 */
// Відповідає за: сигнал про відсутність записів за період (порожній звіт не формується).
public class NoSalesFoundException extends RuntimeException {

    public NoSalesFoundException(YearMonth period) {
        super("Записів не виявлено за період " + period);
    }
}
