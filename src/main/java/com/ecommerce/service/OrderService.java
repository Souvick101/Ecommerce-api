package com.ecommerce.service;

import com.ecommerce.dto.common.PageResponse;
import com.ecommerce.dto.order.OrderResponse;
import com.ecommerce.entity.OrderStatus;

public interface OrderService {
    OrderResponse createOrderFromCart(String userEmail);
    PageResponse<OrderResponse> getOrdersForUser(String userEmail, int page, int size);
    OrderResponse getOrderByIdForUser(Long orderId, String userEmail, boolean isAdmin);
    PageResponse<OrderResponse> getAllOrders(int page, int size);
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
}
