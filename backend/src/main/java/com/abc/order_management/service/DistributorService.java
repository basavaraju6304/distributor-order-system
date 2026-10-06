package com.abc.order_management.service;

import com.abc.order_management.dto.DistributorRequest;
import com.abc.order_management.dto.DistributorResponse;
import com.abc.order_management.entity.Distributor;
import com.abc.order_management.exception.DuplicateResourceException;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.DistributorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistributorService {

    private final DistributorRepository distributorRepository;

    public DistributorResponse create(DistributorRequest req) {
        if (distributorRepository.existsByPhone(req.getPhone())) {
            throw new DuplicateResourceException("Distributor already exists with phone: " + req.getPhone());
        }
        Distributor distributor = Distributor.builder()
                .name(req.getName())
                .city(req.getCity())
                .phone(req.getPhone())
                .build();
        return toResponse(distributorRepository.save(distributor));
    }

    public List<DistributorResponse> getAll() {
        return distributorRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public DistributorResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public DistributorResponse update(Long id, DistributorRequest req) {
        Distributor distributor = findOrThrow(id);
        if (!distributor.getPhone().equals(req.getPhone())
                && distributorRepository.existsByPhone(req.getPhone())) {
            throw new DuplicateResourceException("Distributor already exists with phone: " + req.getPhone());
        }
        distributor.setName(req.getName());
        distributor.setCity(req.getCity());
        distributor.setPhone(req.getPhone());
        return toResponse(distributorRepository.save(distributor));
    }

    public void delete(Long id) {
        Distributor distributor = findOrThrow(id);
        distributor.setActive(false);
        distributorRepository.save(distributor);
    }

    private Distributor findOrThrow(Long id) {
        return distributorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Distributor not found: " + id));
    }

    private DistributorResponse toResponse(Distributor distributor) {
        return DistributorResponse.builder()
                .id(distributor.getId())
                .name(distributor.getName())
                .city(distributor.getCity())
                .phone(distributor.getPhone())
                .build();
    }
}