package mx.ipn.upiicsa.web.contacts.model;

import lombok.*;

/**
 * Modelo plano de un medio de contacto, con su tipo ya resuelto.
 *
 * <p>Guarda el valor capturado (correo, teléfono, dirección…) junto al
 * {@code ContactType} del catálogo para que la vista pinte el nombre del
 * tipo sin consultar la base de datos.
 * Rúbrica: §3 (medio pertenece a un contacto y a un tipo) y §4.2.</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ContactMethod {
    private Integer id;
    private Integer idContact;
    private Integer idType;
    private String value;
    private ContactType type;
}
