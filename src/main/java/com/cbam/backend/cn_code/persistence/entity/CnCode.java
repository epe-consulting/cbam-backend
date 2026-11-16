package com.cbam.backend.cn_code.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "cn_codes",
        indexes = {
                @Index(name = "ux_cn_codes_cn_code", columnList = "cn_code", unique = true)
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CnCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cn_code", nullable = false, length = 32)
    private String cnCode;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    /** CBAM sector, e.g. ALUMINIUM or IRON_AND_STEEL (pre/033). */
    @Column(name = "sector", length = 64)
    private String sector;

    /** Aggregated goods category per 2025/2547 Annex I pt 2 Table 1 (pre/033). */
    @Column(name = "aggregated_goods_category", length = 128)
    private String aggregatedGoodsCategory;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private OffsetDateTime createdAt;
}
