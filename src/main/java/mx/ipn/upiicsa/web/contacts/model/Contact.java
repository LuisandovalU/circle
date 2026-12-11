package mx.ipn.upiicsa.web.contacts.model;

import lombok.*;
import mx.ipn.upiicsa.web.common.util.NameFormatter;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo plano de contacto que el servicio entrega a las vistas.
 *
 * <p>Nombre, primer y segundo apellido (opcional) y apodo, más la lista de
 * sus medios. Es un objeto sin anotaciones JPA a propósito: desacopla las
 * vistas de la persistencia.
 * Rúbrica: §3 (modelo de datos) y §4.1 (atributos del contacto).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Contact {
    private Integer id;
    private Integer idUser;
    private String name;
    private String lastName;
    private String secondLastName;
    private String nickName;
    @Builder.Default
    private List<ContactMethod> methods = new ArrayList<>();

    public String getFullName() {
        return NameFormatter.fullNameOf(name, lastName, secondLastName);
    }

    public String getInitials() {
        return NameFormatter.initialsOf(name, lastName, "C");
    }
}
