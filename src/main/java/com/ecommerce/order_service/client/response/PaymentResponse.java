package com.ecommerce.order_service.client.response;

import com.ecommerce.order_service.client.response.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {
    private String id;
    private String orderId;
    private String paymentMethod;
    private PaymentStatus status;
    private String transactionId;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}
