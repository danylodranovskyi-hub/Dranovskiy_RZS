package com.example.sales.port;

import com.example.sales.domain.Sale;

import java.util.List;

/**
 * Сховище продажів. Реалізація може бути в пам'яті, у БД тощо —
 * решта системи залежить лише від цього інтерфейсу.
 */
// Відповідає за: контракт сховища продажів (додати, список, фільтр за місяцем).
public interface SaleRepository {

    /** Зберегти продаж і повернути його з присвоєним id. */
    Sale add(Sale sale);

    /** Усі продажі, відсортовані за id. */
    List<Sale> findAll();

    /** Продажі за конкретний місяць (рік + номер місяця). */
    List<Sale> findByMonth(int year, int month);
}
