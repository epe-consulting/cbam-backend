package web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateDenominatorRequest {

    @NotBlank(message = "Denominator is required")
    @Size(min = 1, max = 255, message = "Denominator must be between 1 and 255 characters")
    private String denominator;
}
