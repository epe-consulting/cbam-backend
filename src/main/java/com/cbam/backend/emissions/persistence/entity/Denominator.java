package com.cbam.backend.emissions.persistence.entity;

import com.cbam.backend.users.persistence.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "denominator")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Denominator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "denominator", nullable = false, unique = true)
    private String denominator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;
}
