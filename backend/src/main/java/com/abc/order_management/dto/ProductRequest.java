package com.abc.order_management.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter@Setter
public class ProductRequest {

    private String name;
    private String description;
    private BigDecimal price;
}
