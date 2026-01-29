package com.cbam.backend.emissions.persistence.entity;

import com.cbam.backend.users.persistence.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "emission_factor_types")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmissionFactorType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emission_factor_type", nullable = false, unique = true)
    private String emissionFactorType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;
}
