package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import mx.ipn.upiicsa.web.controlacceso.model.User;

/**
 * DTO de edición de la cuenta propia.
 *
 * <p>Igual que el registro pero **sin contraseña**: editar el nombre o el
 * username no debe pedir ni tocar la credencial. La unicidad del username
 * frente a otros usuarios se valida en el controlador con apoyo del servicio.
 * Rúbrica: §5 (validación/unicidad) y §4.5 (solo mi cuenta).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class UpdateUserDto {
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

    public User toEntity() {
        return User.builder()
                .name(name)
                .lastName(lastName)
                .secondLastName(secondLastName)
                .username(username)
                .build();
    }

    public static UpdateUserDto fromEntity(User entity) {
        return UpdateUserDto.builder()
                .name(entity.getName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .username(entity.getUsername())
                .build();
    }
}
