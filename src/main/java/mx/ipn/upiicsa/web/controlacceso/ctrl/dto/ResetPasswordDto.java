package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO del canje de token: token recibido por enlace + contraseña nueva
 * con su confirmación (la coincidencia se valida en el controlador).
 * Rúbrica: §5 (binding/validación) y flujo «Recuperar contraseña».
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ResetPasswordDto {

    private String token;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 6, max = 256, message = "La nueva contraseña debe tener al menos 6 caracteres")
    private String newPassword;

    @NotBlank(message = "Confirma la nueva contraseña")
    private String confirmPassword;
}
