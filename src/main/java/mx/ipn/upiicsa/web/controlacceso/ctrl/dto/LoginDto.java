package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class LoginDto {
    @NotBlank(message = "Favor de proporcionar el usuario")
    private String username;

    @NotBlank(message = "Favor de proporcionar la contraseña")
    private String password;
}
