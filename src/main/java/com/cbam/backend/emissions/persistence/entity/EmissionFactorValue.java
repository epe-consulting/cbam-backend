package com.cbam.backend.emissions.persistence.entity;

import com.cbam.backend.users.persistence.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "emission_factor_values")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmissionFactorValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "value", nullable = false, precision = 20, scale = 8)
    private BigDecimal value;

    @Column(name = "co2", precision = 20, scale = 8)
    private BigDecimal co2;

    @Column(name = "ch4", precision = 20, scale = 8)
    private BigDecimal ch4;

    @Column(name = "n2o", precision = 20, scale = 8)
    private BigDecimal n2o;

    @Column(name = "hfcs", precision = 20, scale = 8)
    private BigDecimal hfcs;

    @Column(name = "pfcs", precision = 20, scale = 8)
    private BigDecimal pfcs;

    @Column(name = "sf6", precision = 20, scale = 8)
    private BigDecimal sf6;

    @Column(name = "nf3", precision = 20, scale = 8)
    private BigDecimal nf3;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "year")
    private Integer year;

    @Column(name = "location")
    private String location;

    @Column(name = "source_name", nullable = false)
    private String sourceName;

    @Column(name = "source_url", nullable = false, columnDefinition = "TEXT")
    private String sourceUrl;

    @Column(name = "source_author", nullable = false)
    private String sourceAuthor;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "emission_factor_value_tags",
            joinColumns = @JoinColumn(name = "emission_factor_value_id")
    )
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
