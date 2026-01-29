package com.cbam.backend.emissions.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "nominator")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Nominator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nominator", nullable = false, unique = true)
    private String nominator;
}
