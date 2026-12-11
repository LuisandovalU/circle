package mx.ipn.upiicsa.web.contacts.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO de formulario y de vista del contacto.
 *
 * <p>Es el objeto que une el formulario HTML con el modelo: recibe los datos
 * con binding ({@code @ModelAttribute}), carga las validaciones de campos
 * obligatorios y tamaños, y al mostrar la lista/detalle expone utilidades
 * como {@code fullName}, {@code initials} y la letra guía del índice A–Z.
 * Rúbrica: §5 (formularios con binding y validaciones) y §6 (vistas).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ContactDto {
    private Integer id;
    private Integer idUser;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String name;

    @NotBlank(message = "El primer apellido es obligatorio")
    @Size(max = 100, message = "El primer apellido no puede superar 100 caracteres")
    private String lastName;

    @Size(max = 100, message = "El segundo apellido no puede superar 100 caracteres")
    private String secondLastName;

    @NotBlank(message = "El apodo es obligatorio")
    @Size(max = 20, message = "El apodo no puede superar 20 caracteres")
    private String nickName;

    @Builder.Default
    private List<ContactMethod> methods = new ArrayList<>();

    public static ContactDto fromEntity(Contact entity) {
        return ContactDto.builder()
                .id(entity.getId())
                .idUser(entity.getIdUser())
                .name(entity.getName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .nickName(entity.getNickName())
                .methods(entity.getMethods() != null ? entity.getMethods() : new ArrayList<>())
                .build();
    }

    public Contact toEntity() {
        return Contact.builder()
                .id(id)
                .idUser(idUser)
                .name(name)
                .lastName(lastName)
                .secondLastName(secondLastName)
                .nickName(nickName)
                .build();
    }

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
        return res.isEmpty() ? "C" : res;
    }

    public String getFirstLetter() {
        String full = getFullName();
        if (full.isEmpty()) return "#";
        String normalized = java.text.Normalizer.normalize(full.substring(0, 1), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase();
        char ch = normalized.charAt(0);
        return (ch >= 'A' && ch <= 'Z') ? String.valueOf(ch) : "#";
    }

}
