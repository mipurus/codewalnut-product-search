package com.codewalnut.catalog.controller;

import com.codewalnut.catalog.exception.GlobalExceptionHandler;
import com.codewalnut.catalog.repository.ProductRepository;
import com.codewalnut.catalog.service.ProductSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductSearchController.class)
@Import({ProductSearchService.class, ProductRepository.class, GlobalExceptionHandler.class})
class ProductSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validSearchReturns200AndDeterministicOrder() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[1].id").value("FIX-002"))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void nonNumericSizeAndInvalidCategoryReturn400() throws Exception {
        mockMvc.perform(get("/api/products/search").param("size", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        mockMvc.perform(get("/api/products/search").param("category", "TO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
