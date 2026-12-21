package com.codewalnut.catalog.repository;

import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.model.Product;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Repository
public class ProductRepository {

    private static final Comparator<Product> DEFAULT_SORT =
            Comparator.comparing(Product::nameKey)
                    .thenComparing(Product::id);

    private final List<Product> products;

    public ProductRepository() {
        this.products = List.of(
                create("FIX-001", "Alpha Drill", Category.TOOLS, 10000, true),
                create("FIX-002", "Alpha Drill", Category.TOOLS, 12000, true),
                create("FIX-003", "Alpha Driver", Category.TOOLS, 8500, true),
                create("FIX-004", "Alpha Hidden", Category.TOOLS, 9900, false),
                create("FIX-005", "A+B Adapter", Category.ELECTRONICS, 2500, true),
                create("FIX-006", "AB Adapter", Category.ELECTRONICS, 2000, true),
                create("FIX-007", "Alpha Notebook", Category.OFFICE, 1500, true)
        );
    }

    private static Product create(String id, String name, Category category, int priceCents, boolean active) {
        return new Product(id, name, name.toLowerCase(Locale.ROOT), category, priceCents, active);
    }

    public SearchResult search(String normalizedPrefix, Category category, int page, int size) {
        List<Product> filtered = products.stream()
                .filter(Product::active)
                .filter(p -> category == null || p.category() == category)
                .filter(p -> normalizedPrefix.isEmpty() || p.nameKey().startsWith(normalizedPrefix))
                .sorted(DEFAULT_SORT)
                .toList();

        long total = filtered.size();
        int offset = page * size;
        List<Product> pageItems = offset >= filtered.size()
                ? List.of()
                : filtered.subList(offset, Math.min(offset + size, filtered.size()));

        return new SearchResult(pageItems, total);
    }

    public record SearchResult(List<Product> items, long total) {
    }
}
