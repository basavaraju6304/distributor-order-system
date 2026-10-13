package com.abc.order_management.service;

import com.abc.order_management.dto.DistributorCreateRequest;
import com.abc.order_management.dto.DistributorLoginResponse;
import com.abc.order_management.dto.DistributorRequest;
import com.abc.order_management.dto.DistributorResponse;
import com.abc.order_management.entity.Distributor;
import com.abc.order_management.entity.Role;
import com.abc.order_management.entity.User;
import com.abc.order_management.exception.DuplicateResourceException;
import com.abc.order_management.exception.ResourceNotFoundException;
import com.abc.order_management.repository.DistributorRepository;
import com.abc.order_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistributorService {

    private final DistributorRepository distributorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public DistributorLoginResponse createWithLogin(DistributorCreateRequest req) {
        if (distributorRepository.existsByPhone(req.getPhone())) {
            throw new DuplicateResourceException("Distributor already exists with phone: " + req.getPhone());
        }
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new DuplicateResourceException("Username already taken: " + req.getUsername());
        }

        User user = userRepository.save(User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.DISTRIBUTOR)
                .build());

        Distributor distributor = distributorRepository.save(Distributor.builder()
                .name(req.getName())
                .city(req.getCity())
                .phone(req.getPhone())
                .user(user)
                .build());

        return DistributorLoginResponse.builder()
                .distributorId(distributor.getId())
                .distributorName(distributor.getName())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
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

    @Transactional
    public void delete(Long id) {
        Distributor distributor = findOrThrow(id);
        distributor.setActive(false);
        if (distributor.getUser() != null) {
            distributor.getUser().setActive(false);
        }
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