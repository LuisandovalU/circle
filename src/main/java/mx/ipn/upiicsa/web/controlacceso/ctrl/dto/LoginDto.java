package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO del formulario de inicio de sesión.
 *
 * <p>Solo transporta {@code username} y {@code password} con su validación
 * de obligatorios para el binding de Thymeleaf; la comparación contra el
 * hash BCrypt ocurre en {@code LoginService}, nunca aquí.
 * Rúbrica: §5 (formularios con binding y validación).</p>
 */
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
