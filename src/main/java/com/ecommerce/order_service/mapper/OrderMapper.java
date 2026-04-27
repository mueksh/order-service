package com.ecommerce.order_service.mapper;

import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.model.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse mapToOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getOrderId())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .orderItems(order.getOrderItems())
                .build();
    }
}
