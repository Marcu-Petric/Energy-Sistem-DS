package com.example.monitoring_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "serial", nullable = false,  unique = true)
    private String serial;

    @Column(name = "name")
    private String name;

    @Column(name = "maximum_consumption", nullable = true)
    private Double maximumConsumption;

    @Column(name = "username", nullable = false)
    private String username;
}
