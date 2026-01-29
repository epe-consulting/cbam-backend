package web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmissionFactorValueRequest {

    @NotNull(message = "Value is required")
    private BigDecimal value;

    private BigDecimal co2;
    private BigDecimal ch4;
    private BigDecimal n2o;
    private BigDecimal hfcs;
    private BigDecimal pfcs;
    private BigDecimal sf6;
    private BigDecimal nf3;

    private String description;

    private Integer year;

    @Size(max = 255)
    private String location;

    @NotBlank(message = "Source name is required")
    @Size(min = 1, max = 255)
    private String sourceName;

    @NotBlank(message = "Source URL is required")
    private String sourceUrl;

    @NotBlank(message = "Source author is required")
    @Size(min = 1, max = 255)
    private String sourceAuthor;

    private List<String> tags;
}
