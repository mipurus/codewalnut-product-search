package com.codewalnut.catalog.dto;

import java.util.List;

public record ProductSearchResponse(
        List<ProductDto> items,
        int page,
        int size,
        long total,
        int totalPages
) {
}
