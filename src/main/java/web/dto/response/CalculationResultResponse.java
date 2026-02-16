package web.dto.response;

import com.cbam.backend.calculation_result.persistence.entity.CalculationResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationResultResponse {

    private Long id;
    private Long calculationId;
    private BigDecimal totalEmissions;
    private String status;
    private Integer reportYear;
    private OffsetDateTime computedAt;
    private List<CalculationResultItemResponse> items;

    public static CalculationResultResponse from(CalculationResult entity) {
        if (entity == null) return null;

        List<CalculationResultItemResponse> itemDtos = entity.getItems() != null
                ? entity.getItems().stream().map(CalculationResultItemResponse::from).toList()
                : Collections.emptyList();

        return new CalculationResultResponse(
                entity.getId(),
                entity.getCalculation() != null ? entity.getCalculation().getId() : null,
                entity.getTotalEmissions(),
                entity.getStatus(),
                entity.getReportYear(),
                entity.getComputedAt(),
                itemDtos
        );
    }
}
