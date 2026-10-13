package com.abc.order_management.dto;

import com.abc.order_management.entity.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private String token;
    private String tokenType;
    private String username;
    private Role role;
}