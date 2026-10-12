package com.abc.order_management.service;

import com.abc.order_management.dto.ProductRequest;
import com.abc.order_management.dto.ProductResponse;
import com.abc.order_management.entity.Product;
import com.abc.order_management.exception.DuplicateResourceException;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.abc.order_management.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private static final Set<String> SORT_FIELDS = Set.of("id", "name", "price");

    public ProductResponse create(ProductRequest req) {

        if(productRepository.existsByName(req.getName())) {
            throw new DuplicateResourceException("Product with name " + req.getName() + " already exists");
        }

        Product product = Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .build();

        return toResponse(productRepository.save(product));
    }

    public List<ProductResponse> getAll() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public ProductResponse update(Long id, ProductRequest req) {
        Product product = findOrThrow(id);
        if(!product.getName().equals(req.getName()) && productRepository.existsByName(req.getName())) {
            throw new DuplicateResourceException("Product with name " + req.getName() + " already exists");
        }
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        return toResponse(productRepository.save(product));

    }

    public void delete(Long id) {
        Product product = findOrThrow(id);
        product.setActive(false);
        productRepository.save(product);
    }

    public PageResponse<ProductResponse> search(String search, int page, int size,
                                                String sortBy, String direction) {
        String field = SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                sort);

        Page<Product> result =
                productRepository.findByActiveTrueAndNameContainingIgnoreCase(search, pageable);

        return PageResponse.from(result.map(this::toResponse));
    }

    private Product findOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }


    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .description(product.getDescription())
                .build();
    }
}
