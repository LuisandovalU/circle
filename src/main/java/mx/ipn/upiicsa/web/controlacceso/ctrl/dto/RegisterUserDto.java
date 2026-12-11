package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import mx.ipn.upiicsa.web.controlacceso.model.User;

/**
 * DTO del formulario de registro.
 *
 * <p>Declara las validaciones de campos obligatorios y tamaños (nombre,
 * apellidos, username 3–50, contraseña mínima 6) que la vista muestra con
 * {@code th:errors} campo por campo. {@code toEntity()} arma el modelo que
 * el servicio persiste ya con la contraseña codificada.
 * Rúbrica: §5 (binding + validaciones básicas) y §6 (formulario).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class RegisterUserDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String name;

    @NotBlank(message = "El primer apellido es obligatorio")
    @Size(max = 100, message = "El primer apellido no puede superar 100 caracteres")
    private String lastName;

    @Size(max = 100, message = "El segundo apellido no puede superar 100 caracteres")
    private String secondLastName;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 256, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    public User toEntity() {
        return User.builder()
                .name(name)
                .lastName(lastName)
                .secondLastName(secondLastName)
                .username(username)
                .password(password)
                .build();
    }
}
