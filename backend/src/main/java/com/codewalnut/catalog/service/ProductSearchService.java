package com.codewalnut.catalog.service;

import com.codewalnut.catalog.dto.ProductDto;
import com.codewalnut.catalog.dto.ProductSearchResponse;
import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class ProductSearchService {

    public static final int MAX_QUERY_LENGTH = 80;
    public static final int MIN_PAGE = 0;
    public static final int MAX_PAGE = 1000;
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    private final ProductRepository productRepository;

    public ProductSearchService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductSearchResponse search(String rawQuery, String rawCategory, int page, int size) {
        String normalizedQuery = normalizeQuery(rawQuery);
        Category category = Category.parseExact(rawCategory).orElse(null);

        if (page < MIN_PAGE || page > MAX_PAGE) {
            throw new IllegalArgumentException("page must be between 0 and 1000");
        }
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }

        ProductRepository.SearchResult result = productRepository.search(normalizedQuery, category, page, size);
        long total = result.total();
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / size);

        List<ProductDto> items = result.items().stream()
                .map(ProductDto::from)
                .toList();

        return new ProductSearchResponse(items, page, size, total, totalPages);
    }

    private String normalizeQuery(String rawQuery) {
        if (rawQuery == null) {
            return "";
        }
        String trimmed = rawQuery.trim();
        if (trimmed.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException("q must be at most " + MAX_QUERY_LENGTH + " characters after trimming");
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }
}
