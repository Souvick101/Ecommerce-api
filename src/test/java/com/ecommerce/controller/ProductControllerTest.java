package com.ecommerce.controller;

import com.ecommerce.dto.product.ProductRequest;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private Category testCategory;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testCategory = categoryRepository.save(Category.builder()
                .name("Books")
                .description("Books and Literature")
                .build());

        testProduct = productRepository.save(Product.builder()
                .name("Spring Boot in Action")
                .description("Comprehensive guide to Spring Boot")
                .price(new BigDecimal("49.99"))
                .stock(20)
                .category(testCategory)
                .build());
    }

    @Test
    void testGetAllProducts_PublicAccess() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    void testGetProductById_PublicAccess() throws Exception {
        mockMvc.perform(get("/api/products/" + testProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Spring Boot in Action"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateProduct_Admin_Success() throws Exception {
        ProductRequest request = ProductRequest.builder()
                .name("Clean Architecture")
                .description("Software Architecture Guide")
                .price(new BigDecimal("39.99"))
                .stock(15)
                .categoryId(testCategory.getId())
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Clean Architecture"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void testCreateProduct_Customer_Forbidden() throws Exception {
        ProductRequest request = ProductRequest.builder()
                .name("Clean Architecture")
                .price(new BigDecimal("39.99"))
                .stock(15)
                .categoryId(testCategory.getId())
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
