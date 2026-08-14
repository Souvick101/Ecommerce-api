package com.ecommerce.controller;

import com.ecommerce.dto.cart.CartItemRequest;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CartAndOrderFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    private Product laptop;

    @BeforeEach
    void setUp() {
        Category tech = categoryRepository.save(Category.builder()
                .name("Tech Hardware")
                .build());

        laptop = productRepository.save(Product.builder()
                .name("Gaming Laptop")
                .description("High end laptop")
                .price(new BigDecimal("1200.00"))
                .stock(5)
                .category(tech)
                .build());
    }

    @Test
    @WithMockUser(username = "customer@ecommerce.com", roles = "CUSTOMER")
    void testCartAndCheckoutFlow_Success() throws Exception {
        // 1. Add item to cart
        CartItemRequest cartRequest = CartItemRequest.builder()
                .productId(laptop.getId())
                .quantity(2)
                .build();

        mockMvc.perform(post("/api/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].quantity").value(2))
                .andExpect(jsonPath("$.data.totalAmount").value(2400.00));

        // 2. Checkout to create order
        mockMvc.perform(post("/api/orders"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalAmount").value(2400.00))
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        // 3. Verify product stock reduced from 5 to 3
        Product updatedProduct = productRepository.findById(laptop.getId()).orElseThrow();
        assertEquals(3, updatedProduct.getStock());

        // 4. Verify cart is cleared
        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    @WithMockUser(username = "customer@ecommerce.com", roles = "CUSTOMER")
    void testAddToCart_InsufficientStock_BadRequest() throws Exception {
        CartItemRequest cartRequest = CartItemRequest.builder()
                .productId(laptop.getId())
                .quantity(10) // Requested 10 when stock is only 5
                .build();

        mockMvc.perform(post("/api/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Insufficient stock for product 'Gaming Laptop'. Available: 5"));
    }

    @Test
    @WithMockUser(username = "customer@ecommerce.com", roles = "CUSTOMER")
    void testOptimisticLocking_VersionIncremented() throws Exception {
        Product p = productRepository.findById(laptop.getId()).orElseThrow();
        Long initialVersion = p.getVersion();

        p.setStock(4);
        productRepository.saveAndFlush(p);

        Product updatedProduct = productRepository.findById(laptop.getId()).orElseThrow();
        assertEquals(initialVersion != null ? initialVersion + 1 : 0L, updatedProduct.getVersion());
    }
}
