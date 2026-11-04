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

    /** What the user produces / exports (free text). */
    @NotBlank(message = "Product description is required")
    private String productDescription;

    /** Annual exported quantity in tonnes (or MWh for electricity). */
    @NotNull(message = "Annual quantity is required")
    @DecimalMin(value = "0.0001", message = "Annual quantity must be positive")
    private BigDecimal annualQuantity;

    /**
     * Estimated actual specific embedded emissions (tCO₂e per tonne, or per MWh for electricity).
     * Optional — if omitted, a sector reference value is used.
     */
    @DecimalMin(value = "0.0", message = "Actual SEE cannot be negative")
    private BigDecimal actualSpecificEmbeddedEmissions;

    /**
     * EU default-value SEE to compare against.
     * Optional — if omitted, a sector reference default (incl. 2026 mark-up) is used.
     */
    @DecimalMin(value = "0.0", message = "Default SEE cannot be negative")
    private BigDecimal defaultSpecificEmbeddedEmissions;

    /** Verifier fee in BAM for the year. Optional — sector suggestion used if omitted. */
    @DecimalMin(value = "0.0", message = "Verification cost cannot be negative")
    private BigDecimal verificationCostBam;

    /** CBAM certificate price in EUR / tCO₂e. Optional — latest published reference used if omitted. */
    @DecimalMin(value = "0.0", message = "Certificate price cannot be negative")
    private BigDecimal certificatePriceEur;

    /**
     * Honeypot for bots — must stay empty. Real users never see/fill this field.
     * If present and non-blank, the request is treated as spam.
     */
    private String website;
}
