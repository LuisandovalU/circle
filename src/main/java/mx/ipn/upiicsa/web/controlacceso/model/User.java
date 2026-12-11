package mx.ipn.upiicsa.web.controlacceso.model;

import lombok.*;
import mx.ipn.upiicsa.web.common.util.NameFormatter;

/**
 * Modelo plano del usuario autenticado y de la cuenta.
 *
 * <p>Nombre, apellidos y username; la contraseña solo existe en tránsito
 * (registro/login) y se anula antes de guardar al usuario en la sesión, así
 * el hash jamás queda expuesto en la sesión ni en las vistas.
 * Rúbrica: §3 (entidad Usuario) y §4.5.</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class User {
    private Integer id;
    private String name;
    private String lastName;
    private String secondLastName;
    private String username;
    private String password;

    public String getFullName() {
        return NameFormatter.fullNameOf(name, lastName, secondLastName);
    }

    public String getInitials() {
        return NameFormatter.initialsOf(name, lastName, "U");
    }
}
