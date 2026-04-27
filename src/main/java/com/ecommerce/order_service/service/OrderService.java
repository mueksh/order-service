package com.ecommerce.order_service.service;

import com.ecommerce.order_service.client.InventoryClient;
import com.ecommerce.order_service.client.PaymentClient;
import com.ecommerce.order_service.client.ProductClient;
import com.ecommerce.order_service.client.request.InventoryRequest;
import com.ecommerce.order_service.client.request.PaymentRequest;
import com.ecommerce.order_service.client.response.PaymentResponse;
import com.ecommerce.order_service.client.response.PaymentStatus;
import com.ecommerce.order_service.client.response.ProductResponse;
import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.exception.OrderNotFoundException;
import com.ecommerce.order_service.mapper.OrderMapper;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderItem;
import com.ecommerce.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final PaymentClient paymentClient;

    public OrderResponse createOrder(OrderRequest request) {

        log.info("Creating order for user {}", request.getUserId());
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        // ==================================================
        // Step 1 Fetch Product & Calculate Price
        // ==================================================

        for (OrderItem item : request.getOrderItems()) {

            ProductResponse product = productClient.getProduct(item.getProductId());

            BigDecimal lineTotal =
                    product.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));

            total = total.add(lineTotal);

            items.add(OrderItem.builder()
                    .productId(item.getProductId())
                    .quantity(item.getQuantity())
                    .price(product.getPrice())
                    .build());
        }

        // ==================================================
        // Step 2 Reserve Inventory
        // ==================================================


        List<InventoryRequest> stockRequest =
                request.getOrderItems().stream()
                        .map(i -> new InventoryRequest(i.getProductId(), i.getQuantity(), null))
                        .toList();

        Boolean reserved = inventoryClient.reserveStock(stockRequest);

        if (!reserved) {
            throw new RuntimeException("Stock unavailable");
        }


        // ==================================================
        // Step 3 Payment
        // ==================================================

        PaymentResponse payment =
                paymentClient.processPayment(
                        new PaymentRequest(request.getUserId(),null, total)
                );

        if (!payment.getStatus().equals("SUCCESS")) {
            throw new RuntimeException("Payment failed");
        }


        // ==================================================
        // Step 4 Save Order
        // ==================================================

        Order order = Order.builder()
                .userId(request.getUserId())
                .orderItems(items)
                .totalAmount(total)
                .status("PLACED")
                .createdAt(LocalDateTime.now())
                .orderItems(request.getOrderItems())
                .build();

        orderRepository.save(order);

        log.info("Order created successfully {}", order.getOrderId());

        return OrderResponse.builder()
                .id(order.getOrderId())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .status("SUCCESS")
                .createdAt(LocalDateTime.now())
                .orderItems(order.getOrderItems())
                .build();
    }


    public List<OrderResponse> getAllOrders() {
        log.info("Fetching all orders");
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(orderMapper::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(String id) {
        log.info("Fetching order with ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Order not found with id: {}", id);
                    return new OrderNotFoundException("Order not found with id: " + id);
                });
        return orderMapper.mapToOrderResponse(order);
    }

    public Boolean hasPurchased(String userId, String productId) {
        log.info("Checking if user {} has purchased product {}", userId, productId);
        return orderRepository.existsByUserIdAndOrderItemsProductId(userId, productId);
    }
}
