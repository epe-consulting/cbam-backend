package web.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CostCalculatorRequest {

    @NotBlank(message = "Product category code is required")
    private String productCategoryCode;

    @NotBlank(message = "Product description is required")
    private String productDescription;

    @NotNull(message = "Annual quantity is required")
    @DecimalMin(value = "0.0001", message = "Annual quantity must be positive")
    private BigDecimal annualQuantity;

    @DecimalMin(value = "0.0", message = "Actual SEE cannot be negative")
    private BigDecimal actualSpecificEmbeddedEmissions;

    @DecimalMin(value = "0.0", message = "Default SEE cannot be negative")
    private BigDecimal defaultSpecificEmbeddedEmissions;

    @DecimalMin(value = "0.0", message = "Verification cost cannot be negative")
    private BigDecimal verificationCostBam;

    @DecimalMin(value = "0.0", message = "Certificate price cannot be negative")
    private BigDecimal certificatePriceEur;

    /** Optional product benchmark (tCO₂e per unit) for free-allocation adjustment. */
    @DecimalMin(value = "0.0", message = "Product benchmark cannot be negative")
    private BigDecimal productBenchmark;

    /** When null/true, apply 2026 CBAM factor × benchmark free-allocation adjustment. */
    private Boolean applyFreeAllocation;

    private String website;
}
