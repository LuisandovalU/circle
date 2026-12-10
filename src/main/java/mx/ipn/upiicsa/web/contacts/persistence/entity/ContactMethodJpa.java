package mx.ipn.upiicsa.web.contacts.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactMethod;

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

    @Column(name = "fk_id_contacto", nullable = false)
    private Integer idContact;

    @Column(name = "fk_id_tipo", nullable = false)
    private Integer idType;

    @Column(name = "tx_valor", length = 255, nullable = false)
    private String value;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_contacto", referencedColumnName = "id_contacto", insertable = false, updatable = false)
    private ContactJpa contact;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_id_tipo", referencedColumnName = "id_tipo", insertable = false, updatable = false)
    private ContactTypeJpa type;

    public static ContactMethodJpa fromEntity(ContactMethod entity) {
        return ContactMethodJpa.builder()
                .id(entity.getId())
                .idContact(entity.getIdContact())
                .idType(entity.getIdType())
                .value(entity.getValue())
                .build();
    }

    public ContactMethod toEntity() {
        return ContactMethod.builder()
                .id(id)
                .idContact(idContact)
                .idType(idType)
                .value(value)
                .type(type != null ? type.toEntity() : null)
                .build();
    }
}
