package com.abc.order_management.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "distributors")
@Getter@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Distributor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false, unique = true)
    private String phone;

    @Builder.Default
    @Column(nullable = false)
    private boolean active= true;

}
