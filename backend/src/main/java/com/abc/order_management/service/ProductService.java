package com.abc.order_management.service;

import com.abc.order_management.dto.ProductRequest;
import com.abc.order_management.dto.ProductResponse;
import com.abc.order_management.entity.Product;
import com.abc.order_management.exception.DuplicateResourceException;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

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
