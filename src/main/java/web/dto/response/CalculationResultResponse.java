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
    /** Unit of totalEmissions; always "t CO2e". */
    private String totalEmissionsUnit;
    private String status;
    private Integer reportYear;
    private OffsetDateTime computedAt;
    private List<CalculationResultItemResponse> items;
    /** Iron & steel warnings ({code, severity, message_bs, context}); empty list otherwise. */
    private Object warnings;

    public static final String TOTAL_EMISSIONS_UNIT = "t CO2e";

    private static final com.fasterxml.jackson.databind.ObjectMapper MAPPER =
            new com.fasterxml.jackson.databind.ObjectMapper();

    private static Object parseWarnings(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return MAPPER.readTree(json);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public static CalculationResultResponse from(CalculationResult entity) {
        if (entity == null) return null;

        List<CalculationResultItemResponse> itemDtos = entity.getItems() != null
                ? entity.getItems().stream().map(CalculationResultItemResponse::from).toList()
                : Collections.emptyList();

        return new CalculationResultResponse(
                entity.getId(),
                entity.getCalculation() != null ? entity.getCalculation().getId() : null,
                entity.getTotalEmissions(),
                TOTAL_EMISSIONS_UNIT,
                entity.getStatus(),
                entity.getReportYear(),
                entity.getComputedAt(),
                itemDtos,
                parseWarnings(entity.getWarningsJson())
        );
    }
}
