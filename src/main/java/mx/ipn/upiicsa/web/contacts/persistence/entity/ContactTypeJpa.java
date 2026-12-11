package mx.ipn.upiicsa.web.contacts.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.model.ContactType;

/**
 * Entidad JPA del catálogo {@code cag01_tipo_contacto}.
 *
 * <p>Los datos del catálogo se cargan por seed (sin CRUD, como pide la
 * rúbrica) y la bandera {@code st_activo} filtra qué tipos se muestran.
 * Rúbrica: §3 (catálogo), §4.3 (datos iniciales, solo activos) y §5 (JPA).</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "cag01_tipo_contacto")
public class ContactTypeJpa {
    @Id
    @SequenceGenerator(name = "cag01_tipo_contacto_id_tipo_seq", sequenceName = "cag01_tipo_contacto_id_tipo_seq", allocationSize = 1)
    @GeneratedValue(generator = "cag01_tipo_contacto_id_tipo_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id_tipo")
    private Integer id;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String name;

    @Column(name = "tx_descripcion", length = 255, nullable = false)
    private String description;

    @Column(name = "st_activo", nullable = false)
    private Boolean active;

    public ContactType toEntity() {
        return ContactType.builder()
                .id(id)
                .name(name)
                .description(description)
                .active(active)
                .build();
    }
}
