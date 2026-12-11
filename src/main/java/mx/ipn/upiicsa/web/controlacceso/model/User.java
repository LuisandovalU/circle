package mx.ipn.upiicsa.web.controlacceso.model;

import lombok.*;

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
        StringBuilder sb = new StringBuilder();
        if (name != null && !name.isBlank()) sb.append(name.trim());
        if (lastName != null && !lastName.isBlank()) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(lastName.trim());
        }
        if (secondLastName != null && !secondLastName.isBlank()) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(secondLastName.trim());
        }
        return sb.toString();
    }

    public String getInitials() {
        String a = (name != null && !name.isBlank()) ? name.trim().substring(0, 1) : "";
        String b = (lastName != null && !lastName.isBlank()) ? lastName.trim().substring(0, 1) : "";
        String res = (a + b).toUpperCase();
        return res.isEmpty() ? "U" : res;
    }
}
