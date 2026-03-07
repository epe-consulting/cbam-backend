package web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductInfoSummaryResponse {
    private String productCategory;
    private String reportingPeriodFrom;
    private String reportingPeriodTo;
}
