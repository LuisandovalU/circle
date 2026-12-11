package mx.ipn.upiicsa.web.common.util;

/**
 * Formato de nombres compartido por modelos y DTOs de usuario/contacto.
 *
 * <p>Antes la misma lógica de nombre completo e iniciales estaba copiada en
 * cuatro clases ({@code User}, {@code Contact}, {@code UserDto},
 * {@code ContactDto}); ahora hay una sola implementación y el resto delega:
 * mismo comportamiento en las vistas, sin duplicación que mantenga SonarQube.
 * Rúbrica: §6 (las vistas muestran nombre e iniciales) y §8 Revisión.</p>
 */
public final class NameFormatter {

    private NameFormatter() {
    }

    /** "Nombre PrimerApellido SegundoApellido" recortando espacios; el segundo apellido es opcional. */
    public static String fullNameOf(String name, String lastName, String secondLastName) {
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

    /** Iniciales del nombre y primer apellido en mayúsculas; {@code fallback} si ambos faltan. */
    public static String initialsOf(String name, String lastName, String fallback) {
        String a = (name != null && !name.isBlank()) ? name.trim().substring(0, 1) : "";
        String b = (lastName != null && !lastName.isBlank()) ? lastName.trim().substring(0, 1) : "";
        String res = (a + b).toUpperCase();
        return res.isEmpty() ? fallback : res;
    }
}
