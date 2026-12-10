package mx.ipn.upiicsa.web.contacts.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.bs.entity.Contact;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactMethod;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;

import java.util.ArrayList;
import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "tag02_contacto")
public class ContactJpa {
    @Id
    @SequenceGenerator(name = "tag02_contacto_id_contacto_seq", sequenceName = "tag02_contacto_id_contacto_seq", allocationSize = 1)
    @GeneratedValue(generator = "tag02_contacto_id_contacto_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id_contacto")
    private Integer id;

    @Column(name = "fk_id_usuario", nullable = false)
    private Integer idUser;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String name;

    @Column(name = "tx_primer_apellido", length = 100, nullable = false)
    private String lastName;

    @Column(name = "tx_segundo_apellido", length = 100)
    private String secondLastName;

    @Column(name = "tx_apodo", length = 20, nullable = false)
    private String nickName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_usuario", referencedColumnName = "id_usuario", insertable = false, updatable = false)
    private UserJpa user;

    @OneToMany(mappedBy = "contact", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<ContactMethodJpa> methods = new ArrayList<>();

    public static ContactJpa fromEntity(Contact entity) {
        return ContactJpa.builder()
                .id(entity.getId())
                .idUser(entity.getIdUser())
                .name(entity.getName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .nickName(entity.getNickName())
                .build();
    }

    public Contact toEntity() {
        List<ContactMethod> methodList = methods == null
                ? new ArrayList<>()
                : methods.stream().map(ContactMethodJpa::toEntity).toList();
        return Contact.builder()
                .id(id)
                .idUser(idUser)
                .name(name)
                .lastName(lastName)
                .secondLastName(secondLastName)
                .nickName(nickName)
                .methods(methodList)
                .build();
    }
}
