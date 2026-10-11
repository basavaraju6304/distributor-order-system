package com.abc.order_management.service;

import com.abc.order_management.dto.OrderItemRequest;
import com.abc.order_management.dto.OrderItemResponse;
import com.abc.order_management.dto.OrderRequest;
import com.abc.order_management.dto.OrderResponse;
import com.abc.order_management.entity.Distributor;
import com.abc.order_management.entity.Order;
import com.abc.order_management.entity.OrderItem;
import com.abc.order_management.entity.Product;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.DistributorRepository;
import com.abc.order_management.repository.OrderRepository;
import com.abc.order_management.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.abc.order_management.entity.OrderStatus;
import com.abc.order_management.exception.InvalidStatusTransitionException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final DistributorRepository distributorRepository;
    private final ProductRepository productRepository;

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        Distributor distributor = distributorRepository.findById(request.getDistributorId())
                .filter(Distributor::isActive)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Distributor not found: " + request.getDistributorId()));

        Order order = Order.builder()
                .distributor(distributor)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest line : request.getItems()) {
            Product product = productRepository.findById(line.getProductId())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + line.getProductId()));

            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(line.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            order.addItem(item);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
        }

        order.setTotalAmount(total);
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getByDistributor(Long distributorId) {
        if (!distributorRepository.existsById(distributorId)) {
            throw new ResourceNotFoundException("Distributor not found: " + distributorId);
        }
        return orderRepository.findByDistributorIdOrderByCreatedAtDesc(distributorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getForDistributor(Long orderId, Long distributorId) {
        Order order = orderRepository.findByIdAndDistributorId(orderId, distributorId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getStatus().canMoveTo(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot change status from " + order.getStatus() + " to " + newStatus);
        }

        order.setStatus(newStatus);
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .distributorId(order.getDistributor().getId())
                .distributorName(order.getDistributor().getName())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(this::toItemResponse).toList())
                .build();
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .lineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .build();
    }
}