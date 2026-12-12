package carmine.pittella.home.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {

    @NotBlank(message = "USERNAME obbligatorio")
    private String username;

    @NotBlank(message = "PASSWORD obbligatoria")
    private String password;
}
