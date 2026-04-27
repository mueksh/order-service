package com.ecommerce.order_service.client;

import com.ecommerce.order_service.client.request.InventoryRequest;
import com.ecommerce.order_service.client.response.InventoryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryClient {

    @PutMapping("/inventories/{id}")
    InventoryResponse update(@PathVariable String id, @RequestBody InventoryRequest request);

    @PostMapping("/inventories/reserve") // Adjust this URL to match your Inventory Service's Controller
    Boolean reserveStock(@RequestBody List<InventoryRequest> requests);
}
