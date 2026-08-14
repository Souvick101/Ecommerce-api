package com.ecommerce.service;

import com.ecommerce.dto.common.PageResponse;
import com.ecommerce.dto.product.ProductRequest;
import com.ecommerce.dto.product.ProductResponse;
import com.ecommerce.dto.product.ProductSearchCriteria;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request);
    PageResponse<ProductResponse> getAllProducts(ProductSearchCriteria criteria);
    ProductResponse getProductById(Long id);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void deleteProduct(Long id);
}
