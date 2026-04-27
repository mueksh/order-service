package com.ecommerce.order_service.client.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventoryResponse {
    private String id;
    private String productId;
    private Integer quantity;
    private Integer reservedQuantity;
}