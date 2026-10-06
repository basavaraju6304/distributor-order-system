package com.abc.order_management.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DistributorResponse {

    private Long id;
    private String name;
    private String city;
    private String phone;
}