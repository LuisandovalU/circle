package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO de "Olvidé mi contraseña": solo pide el username de la cuenta.
 *
 * <p>La respuesta es siempre genérica (exista o no la cuenta) para no
 * revelar qué usuarios están registrados.
 * Rúbrica: §5 (binding/validación) y flujo «Recuperar contraseña».</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ForgotPasswordDto {

    @NotBlank(message = "Escribe tu nombre de usuario")
    private String username;
}
