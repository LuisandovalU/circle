package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import lombok.*;
import mx.ipn.upiicsa.web.common.util.NameFormatter;
import mx.ipn.upiicsa.web.controlacceso.model.User;

/**
 * DTO de presentación del usuario para la pantalla "Mi cuenta".
 *
 * <p>Existe para que la vista nunca reciba el hash de la contraseña: solo
 * viajan nombre, apellidos y username.
 * Rúbrica: §4.5 (control de acceso) y §6 (vista de cuenta).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class UserDto {
    private Integer id;
    private String name;
    private String lastName;
    private String secondLastName;
    private String username;

    public static UserDto fromEntity(User entity) {
        return UserDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .username(entity.getUsername())
                .build();
    }

    public String getFullName() {
        return NameFormatter.fullNameOf(name, lastName, secondLastName);
    }
}
