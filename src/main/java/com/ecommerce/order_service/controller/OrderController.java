package com.ecommerce.order_service.controller;

import com.ecommerce.order_service.dto.OrderRequest;
import com.ecommerce.order_service.dto.OrderResponse;
import com.ecommerce.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    // Create a new order
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest orderRequest) {
        log.info("Received request to create order: {}", orderRequest);
        OrderResponse orderResponse = orderService.createOrder(orderRequest);
        log.info("Order created successfully with ID: {}", orderResponse.getId());
        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);
    }


    // Retrieve all orders
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        log.info("Fetching all orders");
        List<OrderResponse> orders = orderService.getAllOrders();
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    // Retrieve a specific order by ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String id) {
        log.info("Fetching order with ID: {}", id);
        OrderResponse orderResponse = orderService.getOrderById(id);
        return new ResponseEntity<>(orderResponse, HttpStatus.OK);
    }

    @GetMapping("/verified")
    public ResponseEntity<Boolean> hasPurchased(
            @RequestParam String userId,
            @RequestParam String productId) {
        log.info("Checking if user {} has purchased product {}", userId, productId);
        Boolean hasPurchased = orderService.hasPurchased(userId, productId);
        return ResponseEntity.ok(hasPurchased);
    }
}
