package web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmissionFactorRequest {

    @NotBlank(message = "Sector is required")
    @Size(min = 1, max = 255)
    private String sector;

    @NotBlank(message = "Subsector is required")
    @Size(min = 1, max = 255)
    private String subsector;

    @NotBlank(message = "Subsubsector is required")
    @Size(min = 1, max = 255)
    private String subsubsector;

    @NotBlank(message = "Emission factor name is required")
    @Size(min = 1, max = 255)
    private String emissionFactorName;

    private Long emissionFactorTypeId;
    private Long nominatorId;
    private Long denominatorId;
    private Long emissionFactorValueId;
    private Long createdByUserId;
}
