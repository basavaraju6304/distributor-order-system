package com.abc.order_management.controller;

import com.abc.order_management.dto.OrderRequest;
import com.abc.order_management.dto.OrderResponse;
import com.abc.order_management.dto.StatusUpdateRequest;
import com.abc.order_management.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.abc.order_management.dto.PageResponse;
import com.abc.order_management.entity.OrderStatus;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse created = orderService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

//    @GetMapping
//    public List<OrderResponse> getAll() {
//        return orderService.getAll();
//    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @GetMapping
    public PageResponse<OrderResponse> getAll(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.searchAll(status, page, size);
    }

    @GetMapping("/distributor/{distributorId}")
    public PageResponse<OrderResponse> getByDistributor(
            @PathVariable Long distributorId,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.searchByDistributor(distributorId, status, page, size);
    }

//    @GetMapping("/distributor/{distributorId}")
//    public List<OrderResponse> getByDistributor(@PathVariable Long distributorId) {
//        return orderService.getByDistributor(distributorId);
//    }

    @GetMapping("/distributor/{distributorId}/{orderId}")
    public OrderResponse getForDistributor(@PathVariable Long distributorId,
                                           @PathVariable Long orderId) {
        return orderService.getForDistributor(orderId, distributorId);
    }

    @PutMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody StatusUpdateRequest request) {
        return orderService.updateStatus(id, request.getStatus());
    }
}