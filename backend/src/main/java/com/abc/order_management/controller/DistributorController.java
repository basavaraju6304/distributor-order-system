package com.abc.order_management.controller;

import com.abc.order_management.dto.DistributorRequest;
import com.abc.order_management.dto.DistributorResponse;
import com.abc.order_management.dto.ProductRequest;
import com.abc.order_management.dto.ProductResponse;
import com.abc.order_management.entity.Distributor;
import com.abc.order_management.service.DistributorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/distributors")
public class DistributorController {

    private final DistributorService distributorService;

    @PostMapping
    public ResponseEntity<DistributorResponse> create(@Valid @RequestBody DistributorRequest request) {

         DistributorResponse create =  distributorService.create(request);
         return ResponseEntity.status(HttpStatus.CREATED).body(create);

    }

    @GetMapping
    public List<DistributorResponse> getAll() {
        return distributorService.getAll();
    }

    @GetMapping("/{id}")
    public DistributorResponse getById(@PathVariable Long id){
        return distributorService.getById(id);
    }

    @PutMapping("/{id}")
    public DistributorResponse update(@PathVariable Long id, @RequestBody DistributorRequest req){

        return  distributorService.update(id, req);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id){

        distributorService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
