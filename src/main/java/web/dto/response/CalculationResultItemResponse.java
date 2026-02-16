package web.dto.response;

import com.cbam.backend.calculation_result.persistence.entity.CalculationResultItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResultItemResponse {

    private Long id;
    private String formulaCode;
    private String outputCode;
    private String passCode;
    private Integer entryIndex;
    private String expression;
    private String inputSnapshot;
    private BigDecimal resultValue;
    private OffsetDateTime computedAt;

    public static CalculationResultItemResponse from(CalculationResultItem entity) {
        if (entity == null) return null;
        return new CalculationResultItemResponse(
                entity.getId(),
                entity.getFormulaCode(),
                entity.getOutputCode(),
                entity.getPassCode(),
                entity.getEntryIndex(),
                entity.getExpression(),
                entity.getInputSnapshot(),
                entity.getResultValue(),
                entity.getComputedAt()
        );
    }
}
