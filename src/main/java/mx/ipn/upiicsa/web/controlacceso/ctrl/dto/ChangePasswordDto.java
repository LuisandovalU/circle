package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO del cambio de contraseña de la cuenta propia.
 *
 * <p>Exige la contraseña <b>actual</b> además de la nueva: cambiar la
 * credencial con una sesión secuestrada no debe bastar, hay que conocer
 * la clave vigente. La confirmación se valida contra la nueva en el
 * controlador (binding + {@code BindingResult}).
 * Rúbrica: §5 (validación de formularios) y lista oficial del proyecto
 * en la web del curso («Cambiar contraseña»).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ChangePasswordDto {

    @NotBlank(message = "Escribe tu contraseña actual")
    private String currentPassword;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 6, max = 256, message = "La nueva contraseña debe tener al menos 6 caracteres")
    private String newPassword;

    @NotBlank(message = "Confirma la nueva contraseña")
    private String confirmPassword;
}
