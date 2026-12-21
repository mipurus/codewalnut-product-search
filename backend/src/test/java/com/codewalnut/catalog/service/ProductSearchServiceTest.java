package com.codewalnut.catalog.service;

import com.codewalnut.catalog.dto.ProductDto;
import com.codewalnut.catalog.dto.ProductSearchResponse;
import com.codewalnut.catalog.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductSearchServiceTest {

    private ProductSearchService service;

    @BeforeEach
    void setUp() {
        service = new ProductSearchService(new ProductRepository());
    }

    @Test
    void a3_trimmedCaseInsensitivePrefixExcludesHidden() {
        ProductSearchResponse response = service.search("  ALPHA  ", "TOOLS", 0, 20);
        List<String> ids = response.items().stream().map(ProductDto::id).toList();
        assertEquals(List.of("FIX-001", "FIX-002", "FIX-003"), ids);
        assertEquals(3, response.total());
        assertEquals(1, response.totalPages());
    }

    @Test
    void a4_literalPrefixDoesNotEvaluateRegex() {
        ProductSearchResponse plusResult = service.search("A+B", "", 0, 20);
        assertEquals(List.of("FIX-005"), plusResult.items().stream().map(ProductDto::id).toList());

        ProductSearchResponse wildcardResult = service.search(".*", "", 0, 20);
        assertEquals(0, wildcardResult.total());
        assertEquals(0, wildcardResult.totalPages());
        assertTrue(wildcardResult.items().isEmpty());
    }

    @Test
    void a5_categoryOfficeAndInvalidCategory() {
        ProductSearchResponse office = service.search("alpha", "OFFICE", 0, 20);
        assertEquals(List.of("FIX-007"), office.items().stream().map(ProductDto::id).toList());

        assertThrows(IllegalArgumentException.class, () -> service.search("", "TO", 0, 20));
        assertThrows(IllegalArgumentException.class, () -> service.search("", "tools", 0, 20));
    }

    @Test
    void a6_paginationAndOutOfRangeValidPage() {
        ProductSearchResponse page0 = service.search("alpha", "TOOLS", 0, 2);
        assertEquals(List.of("FIX-001", "FIX-002"), page0.items().stream().map(ProductDto::id).toList());
        assertEquals(3, page0.total());
        assertEquals(2, page0.totalPages());

        ProductSearchResponse page1 = service.search("alpha", "TOOLS", 1, 2);
        assertEquals(List.of("FIX-003"), page1.items().stream().map(ProductDto::id).toList());

        ProductSearchResponse page2 = service.search("alpha", "TOOLS", 2, 2);
        assertTrue(page2.items().isEmpty());
        assertEquals(3, page2.total());
        assertEquals(2, page2.totalPages());
    }

    @Test
    void a7_validationBounds() {
        assertThrows(IllegalArgumentException.class, () -> service.search("", "", -1, 20));
        assertThrows(IllegalArgumentException.class, () -> service.search("", "", 1001, 20));
        assertThrows(IllegalArgumentException.class, () -> service.search("", "", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> service.search("", "", 0, 101));
        assertThrows(IllegalArgumentException.class, () -> service.search("a".repeat(81), "", 0, 20));
    }
}
