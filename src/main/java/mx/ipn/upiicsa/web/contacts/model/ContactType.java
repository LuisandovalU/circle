package mx.ipn.upiicsa.web.contacts.model;

import lombok.*;

/**
 * Modelo plano del tipo de contacto del catálogo.
 *
 * <p>{@code active} ({@code st_activo}) es la bandera que decide si un tipo
 * aparece en los formularios: solo los activos se ofrecen y se aceptan al
 * guardar un medio.
 * Rúbrica: §3 (catálogo) y §4.3 (solo tipos activos).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ContactType {
    private Integer id;
    private String name;
    private String description;
    private Boolean active;
}
