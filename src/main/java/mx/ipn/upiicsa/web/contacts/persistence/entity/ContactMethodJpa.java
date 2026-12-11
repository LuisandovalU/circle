package mx.ipn.upiicsa.web.contacts.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;

/**
 * Entidad JPA de {@code tag03_medio_contacto}.
 *
 * <p>Las relaciones con contacto y tipo son las dueñas de las FK
 * ({@code fk_id_contacto} / {@code fk_id_tipo}), siempre {@code LAZY}:
 * no se cargan hasta que el servicio las necesita dentro de su transacción.
 * Antes el tipo era {@code EAGER} y eso disparaba consultas extra en cadena.</p>
 * <p>Rúbrica: §3 (un contacto tiene muchos medios; cada medio pertenece a un tipo) y §4.2.</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "tag03_medio_contacto")
public class ContactMethodJpa {
    @Id
    @SequenceGenerator(name = "tag03_medio_contacto_id_medio_contacto_seq", sequenceName = "tag03_medio_contacto_id_medio_contacto_seq", allocationSize = 1)
    @GeneratedValue(generator = "tag03_medio_contacto_id_medio_contacto_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id_medio_contacto")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_contacto", referencedColumnName = "id_contacto", nullable = false)
    private ContactJpa contact;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_tipo", referencedColumnName = "id_tipo", nullable = false)
    private ContactTypeJpa type;

    @Column(name = "tx_valor", length = 255, nullable = false)
    private String value;

    public static ContactMethodJpa fromEntity(ContactMethod entity) {
        return ContactMethodJpa.builder()
                .id(entity.getId())
                .contact(entity.getIdContact() != null
                        ? ContactJpa.builder().id(entity.getIdContact()).build() : null)
                .type(entity.getIdType() != null
                        ? ContactTypeJpa.builder().id(entity.getIdType()).build() : null)
                .value(entity.getValue())
                .build();
    }

    public ContactMethod toEntity() {
        return ContactMethod.builder()
                .id(id)
                .idContact(contact != null ? contact.getId() : null)
                .idType(type != null ? type.getId() : null)
                .value(value)
                .type(type != null ? type.toEntity() : null)
                .build();
    }
}
