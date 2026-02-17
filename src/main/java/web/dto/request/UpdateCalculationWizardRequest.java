package web.dto.request;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCalculationWizardRequest {

    /**
     * Current step code (e.g. PRODUCT_INFO, ALU_DECLARATION). Optional on PATCH; if null, not updated.
     */
    @Size(max = 64)
    private String currentStep;

    /**
     * Current pass code (e.g. PRIMARY, SECONDARY). Optional on PATCH; if null, not updated.
     * Use empty string "" to explicitly clear the pass code.
     */
    @Size(max = 128)
    private String currentPassCode;

    /**
     * Calculation status (DRAFT, IN_PROGRESS, COMPLETED, CANCELLED). Optional on PATCH; if null, not updated.
     */
    private Calculation.CalculationStatus status;
}
