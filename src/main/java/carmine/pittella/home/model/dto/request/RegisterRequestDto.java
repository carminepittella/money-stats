package carmine.pittella.home.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {

    @NotBlank(message = "NOME obbligatorio")
    @Size(max = 50, message = "NOME: massimo 50 caratteri")
    private String nome;

    @NotBlank(message = "COGNOME obbligatorio")
    @Size(max = 50, message = "COGNOME: massimo 50 caratteri")
    private String cognome;

    @NotBlank(message = "USERNAME obbligatorio")
    @Size(max = 50, message = "USERNAME: massimo 50 caratteri")
    private String username;

    // BCrypt considera solo i primi 72 byte
    @NotBlank(message = "PASSWORD obbligatoria")
    @Size(min = 8, max = 72, message = "PASSWORD: da 8 a 72 caratteri")
    private String password;

    @NotBlank(message = "CONFERMA PASSWORD obbligatoria")
    private String confermaPassword;
}
