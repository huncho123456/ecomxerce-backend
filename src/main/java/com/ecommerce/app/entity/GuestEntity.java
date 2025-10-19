package com.ecommerce.app.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "guests")
public class GuestEntity {

    @Id
    private UUID id = UUID.randomUUID();

    @Column(name = "instant", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}


