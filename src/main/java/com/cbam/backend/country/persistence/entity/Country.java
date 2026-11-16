package com.cbam.backend.country.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "countries",
        indexes = {
                @Index(name = "ux_countries_country", columnList = "country", unique = true)
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "country", nullable = false)
    private String country;

    @Column(name = "is_eu", nullable = false)
    private Boolean isEu = false;

    /** Outside CBAM per CBAM-R Annex III pt 1 (Iceland, Liechtenstein, Norway, Switzerland). */
    @Column(name = "is_cbam_exempt", nullable = false)
    private Boolean isCbamExempt = false;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime createdAt;
}
