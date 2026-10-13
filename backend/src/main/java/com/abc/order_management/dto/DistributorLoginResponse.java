package com.abc.order_management.dto;

import com.abc.order_management.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DistributorLoginResponse {

    private Long distributorId;
    private String distributorName;
    private String username;
    private Role role;
}