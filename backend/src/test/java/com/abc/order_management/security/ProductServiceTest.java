package com.abc.order_management.security;

import com.abc.order_management.dto.ProductRequest;
import com.abc.order_management.dto.ProductResponse;
import com.abc.order_management.entity.Product;
import com.abc.order_management.exception.DuplicateResourceException;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.ProductRepository;
import com.abc.order_management.service.ProductService;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // ---------- small helper methods to build test data ----------

    private ProductRequest makeRequest(String name, String description, String price) {
        ProductRequest request = new ProductRequest();
        request.setName(name);
        request.setDescription(description);
        request.setPrice(new BigDecimal(price));
        return request;
    }

    private Product makeProduct(Long id, String name, String price) {
        return Product.builder()
                .id(id)
                .name(name)
                .description("Box of 24")
                .price(new BigDecimal(price))
                .build();
    }

    // ---------- create ----------

    @Test
    void create_whenNameIsNew_savesAndReturnsResponse() {
        ProductRequest request = makeRequest("Cola", "Box of 24", "450.00");
        when(productRepository.existsByName("Cola")).thenReturn(false);
        // save() returns the same product, with an id like the database would give
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        ProductResponse response = productService.create(request);

        assertEquals(1L, response.getId());
        assertEquals("Cola", response.getName());
        assertEquals(new BigDecimal("450.00"), response.getPrice());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_whenNameAlreadyExists_throwsDuplicateAndDoesNotSave() {
        ProductRequest request = makeRequest("Cola", "Box of 24", "450.00");
        when(productRepository.existsByName("Cola")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> productService.create(request));

        verify(productRepository, never()).save(any(Product.class));
    }

    // ---------- getById ----------

    @Test
    void getById_whenProductExists_returnsResponse() {
        Product product = makeProduct(5L, "Cola", "450.00");
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getById(5L);

        assertEquals(5L, response.getId());
        assertEquals("Cola", response.getName());
    }

    @Test
    void getById_whenProductMissing_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.getById(99L));
    }

    // ---------- update ----------

    @Test
    void update_whenNewNameBelongsToAnotherProduct_throwsDuplicate() {
        Product existing = makeProduct(1L, "Cola", "450.00");
        ProductRequest request = makeRequest("Pepsi", "Box of 24", "400.00");
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.existsByName("Pepsi")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> productService.update(1L, request));

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void update_whenNameIsSame_skipsDuplicateCheckAndSavesNewPrice() {
        Product existing = makeProduct(1L, "Cola", "450.00");
        ProductRequest request = makeRequest("Cola", "Box of 24", "500.00");
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.update(1L, request);

        assertEquals(new BigDecimal("500.00"), response.getPrice());
        // The name did not change, so the service must not ask about duplicates
        verify(productRepository, never()).existsByName(any());
    }

    // ---------- delete (soft delete) ----------

    @Test
    void delete_marksProductInactiveAndDoesNotRemoveRow() {
        Product product = makeProduct(1L, "Cola", "450.00");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.delete(1L);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void delete_whenProductMissing_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.delete(99L));

        verify(productRepository, never()).save(any(Product.class));
    }

    // ---------- search ----------

    @Test
    void search_whenSizeIsTooBig_limitsPageSizeTo50() {
        when(productRepository.findByActiveTrueAndNameContainingIgnoreCase(eq(""), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        productService.search("", 0, 1000, "name", "asc");

        // Catch the Pageable that the service sent to the repository
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository)
                .findByActiveTrueAndNameContainingIgnoreCase(eq(""), captor.capture());
        assertEquals(50, captor.getValue().getPageSize());
    }

    @Test
    void search_whenSortFieldIsUnknown_sortsById() {
        when(productRepository.findByActiveTrueAndNameContainingIgnoreCase(eq(""), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        productService.search("", 0, 5, "hack", "asc");

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(productRepository)
                .findByActiveTrueAndNameContainingIgnoreCase(eq(""), captor.capture());
        assertNotNull(captor.getValue().getSort().getOrderFor("id"));
        assertNull(captor.getValue().getSort().getOrderFor("hack"));
    }
}