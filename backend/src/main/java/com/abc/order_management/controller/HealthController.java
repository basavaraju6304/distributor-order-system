package com.abc.order_management.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/healthTest")
    public String healthTest(){
        return "My order management app is successfully running";
    }
}
