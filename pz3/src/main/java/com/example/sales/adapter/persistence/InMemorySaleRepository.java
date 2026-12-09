package com.example.sales.adapter.persistence;

import com.example.sales.domain.Sale;
import com.example.sales.port.SaleRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Потокобезпечне сховище продажів у пам'яті
 * Реалізує {@link SaleRepository}; заміна на JPA-реалізацію не зачепить решту коду.
 */
// Відповідає за: зберігання продажів у пам'яті (ConcurrentHashMap, без БД).
@Repository
public class InMemorySaleRepository implements SaleRepository {

    private final ConcurrentHashMap<Long, Sale> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong();

    @Override
    public Sale add(Sale sale) {
        long id = idSequence.incrementAndGet();
        Sale saved = new Sale(id, sale.manager(), sale.product(), sale.amount(), sale.region(), sale.date());
        storage.put(id, saved);
        return saved;
    }

    @Override
    public List<Sale> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Sale::id))
                .toList();
    }

    @Override
    public List<Sale> findByMonth(int year, int month) {
        return storage.values().stream()
                .filter(s -> s.date().getYear() == year && s.date().getMonthValue() == month)
                .sorted(Comparator.comparing(Sale::date))
                .toList();
    }

    /** Очистити сховище (потрібно тестам для ізоляції стану). */
    public void clear() {
        storage.clear();
        idSequence.set(0);
    }
}
