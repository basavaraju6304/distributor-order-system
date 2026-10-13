package com.abc.order_management.controller;

import com.abc.order_management.dto.DistributorCreateRequest;
import com.abc.order_management.dto.DistributorLoginResponse;
import com.abc.order_management.dto.DistributorRequest;
import com.abc.order_management.dto.DistributorResponse;
import com.abc.order_management.service.DistributorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/distributors")
@RequiredArgsConstructor
public class DistributorController {

    private final DistributorService distributorService;

    @PostMapping
    public ResponseEntity<DistributorLoginResponse> create(
            @Valid @RequestBody DistributorCreateRequest request) {
        DistributorLoginResponse created = distributorService.createWithLogin(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<DistributorResponse> getAll() {
        return distributorService.getAll();
    }

    @GetMapping("/{id}")
    public DistributorResponse getById(@PathVariable Long id) {
        return distributorService.getById(id);
    }

    @PutMapping("/{id}")
    public DistributorResponse update(@PathVariable Long id,
                                      @Valid @RequestBody DistributorRequest request) {
        return distributorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        distributorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}