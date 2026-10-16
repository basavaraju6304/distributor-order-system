package com.abc.order_management.security;

import com.abc.order_management.dto.OrderItemRequest;
import com.abc.order_management.dto.OrderRequest;
import com.abc.order_management.dto.OrderResponse;
import com.abc.order_management.entity.Distributor;
import com.abc.order_management.entity.Order;
import com.abc.order_management.entity.OrderStatus;
import com.abc.order_management.entity.Product;
import com.abc.order_management.exception.InvalidStatusTransitionException;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.DistributorRepository;
import com.abc.order_management.repository.OrderRepository;
import com.abc.order_management.repository.ProductRepository;
import com.abc.order_management.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DistributorRepository distributorRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    // ---------- small helper methods to build test data ----------

    private Distributor makeDistributor(Long id, String name, boolean active) {
        Distributor distributor = Distributor.builder()
                .id(id)
                .name(name)
                .build();
        distributor.setActive(active);
        return distributor;
    }

    private Product makeProduct(Long id, String name, String price, boolean active) {
        Product product = Product.builder()
                .id(id)
                .name(name)
                .price(new BigDecimal(price))
                .build();
        product.setActive(active);
        return product;
    }

    private OrderItemRequest makeLine(Long productId, int quantity) {
        OrderItemRequest line = new OrderItemRequest();
        line.setProductId(productId);
        line.setQuantity(quantity);
        return line;
    }

    private OrderRequest makeRequest(OrderItemRequest... lines) {
        OrderRequest request = new OrderRequest();
        request.setItems(List.of(lines));
        return request;
    }

    private Order makeOrder(Long id, Distributor distributor) {
        return Order.builder()
                .id(id)
                .distributor(distributor)
                .build();
    }

    // ---------- placeOrder ----------

    @Test
    void placeOrder_calculatesTotalAndCopiesProductPrice() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        Product cola = makeProduct(10L, "Cola", "450.00", true);
        Product pepsi = makeProduct(11L, "Pepsi", "100.50", true);
        OrderRequest request = makeRequest(makeLine(10L, 2), makeLine(11L, 3));

        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(distributor));
        when(productRepository.findById(10L)).thenReturn(Optional.of(cola));
        when(productRepository.findById(11L)).thenReturn(Optional.of(pepsi));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.placeOrder("ravi", request);

        // 450.00 x 2 = 900.00   and   100.50 x 3 = 301.50   so total = 1201.50
        assertEquals(0, new BigDecimal("1201.50").compareTo(response.getTotalAmount()));
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertEquals(2, response.getItems().size());
        assertEquals(0, new BigDecimal("450.00").compareTo(response.getItems().get(0).getUnitPrice()));
        assertEquals(0, new BigDecimal("900.00").compareTo(response.getItems().get(0).getLineTotal()));
        assertEquals("Ravi Traders", response.getDistributorName());
    }

    @Test
    void placeOrder_whenProductMissing_throwsNotFoundAndDoesNotSave() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        OrderRequest request = makeRequest(makeLine(99L, 1));

        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(distributor));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder("ravi", request));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_whenProductIsInactive_throwsNotFoundAndDoesNotSave() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        Product deletedProduct = makeProduct(10L, "Old Cola", "450.00", false);
        OrderRequest request = makeRequest(makeLine(10L, 1));

        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(distributor));
        when(productRepository.findById(10L)).thenReturn(Optional.of(deletedProduct));

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder("ravi", request));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_whenDistributorNotFound_throwsNotFound() {
        OrderRequest request = makeRequest(makeLine(10L, 1));
        when(distributorRepository.findByUserUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder("ghost", request));

        verify(productRepository, never()).findById(any());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_whenDistributorIsInactive_throwsNotFound() {
        Distributor inactive = makeDistributor(1L, "Ravi Traders", false);
        OrderRequest request = makeRequest(makeLine(10L, 1));
        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(inactive));

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.placeOrder("ravi", request));

        verify(orderRepository, never()).save(any(Order.class));
    }

    // ---------- updateStatus ----------

    @Test
    void updateStatus_withValidNextStep_changesStatus() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        Order order = makeOrder(7L, distributor);   // new orders start as PENDING
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.updateStatus(7L, OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void updateStatus_withIllegalJump_throwsAndKeepsOldStatus() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        Order order = makeOrder(7L, distributor);   // PENDING
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));

        assertThrows(InvalidStatusTransitionException.class,
                () -> orderService.updateStatus(7L, OrderStatus.DELIVERED));

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void updateStatus_whenOrderMissing_throwsNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.updateStatus(99L, OrderStatus.CONFIRMED));
    }

    // ---------- getMine (ownership) ----------

    @Test
    void getMine_whenOrderBelongsToThisDistributor_returnsOrder() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        Order order = makeOrder(5L, distributor);
        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(distributor));
        when(orderRepository.findByIdAndDistributorId(5L, 1L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getMine("ravi", 5L);

        assertEquals(5L, response.getId());
        assertEquals(1L, response.getDistributorId());
    }

    @Test
    void getMine_whenOrderBelongsToAnotherDistributor_throwsNotFound() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(distributor));
        // Order 5 exists, but for another distributor, so this query finds nothing
        when(orderRepository.findByIdAndDistributorId(5L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getMine("ravi", 5L));
    }

    // ---------- searchMine ----------

    @Test
    void searchMine_withoutStatus_usesAllMyOrdersQueryNewestFirstMax50() {
        Distributor distributor = makeDistributor(1L, "Ravi Traders", true);
        when(distributorRepository.findByUserUsername("ravi")).thenReturn(Optional.of(distributor));
        when(orderRepository.findByDistributorId(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        orderService.searchMine("ravi", null, 0, 1000);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(orderRepository).findByDistributorId(eq(1L), captor.capture());
        verify(orderRepository, never())
                .findByDistributorIdAndStatus(any(), any(), any(Pageable.class));

        assertEquals(50, captor.getValue().getPageSize());
        assertNotNull(captor.getValue().getSort().getOrderFor("createdAt"));
        assertTrue(captor.getValue().getSort().getOrderFor("createdAt").isDescending());
    }
}