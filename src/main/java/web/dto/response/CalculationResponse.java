package web.dto.response;

import com.cbam.backend.calculation.persistence.entity.Calculation;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResponse {

    private Long id;
    private Calculation.CalculationStatus status;
    private String currentStep;
    private String currentPassCode;
    private OffsetDateTime createdAt;
    private OffsetDateTime modifiedAt;

    public static CalculationResponse from(Calculation entity) {
        if (entity == null) return null;
        return new CalculationResponse(
                entity.getId(),
                entity.getStatus(),
                entity.getCurrentStep(),
                entity.getCurrentPassCode(),
                entity.getCreatedAt(),
                entity.getModifiedAt()
        );
    }
}
