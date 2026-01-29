package web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEmissionFactorTypeRequest {

    @NotBlank(message = "Emission factor type is required")
    @Size(min = 1, max = 255, message = "Emission factor type must be between 1 and 255 characters")
    private String emissionFactorType;
}
