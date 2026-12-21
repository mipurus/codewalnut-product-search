package com.codewalnut.catalog.model;

import java.util.Optional;

public enum Category {
    TOOLS,
    OFFICE,
    ELECTRONICS;

    public static Optional<Category> parseExact(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Optional.empty();
        }
        String trimmed = raw.trim();
        for (Category c : values()) {
            if (c.name().equals(trimmed)) {
                return Optional.of(c);
            }
        }
        throw new IllegalArgumentException(
                "Invalid category '" + trimmed + "'. Allowed values: TOOLS, OFFICE, ELECTRONICS"
        );
    }
}
