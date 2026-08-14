package com.ecommerce.mapper;

import com.ecommerce.dto.order.OrderItemResponse;
import com.ecommerce.dto.order.OrderResponse;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderItemResponse toItemDto(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }
        BigDecimal subTotal = orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));

        return OrderItemResponse.builder()
                .id(orderItem.getId())
                .productId(orderItem.getProduct() != null ? orderItem.getProduct().getId() : null)
                .productName(orderItem.getProductName())
                .price(orderItem.getPrice())
                .quantity(orderItem.getQuantity())
                .subTotal(subTotal)
                .build();
    }

    public OrderResponse toDto(Order order) {
        if (order == null) {
            return null;
        }

        List<OrderItemResponse> itemDtos = order.getOrderItems() == null ? Collections.emptyList() :
                order.getOrderItems().stream()
                        .map(this::toItemDto)
                        .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getUser() != null ? order.getUser().getId() : null)
                .customerName(order.getUser() != null ? order.getUser().getName() : null)
                .customerEmail(order.getUser() != null ? order.getUser().getEmail() : null)
                .orderItems(itemDtos)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
