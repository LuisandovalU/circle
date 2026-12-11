package mx.ipn.upiicsa.web.contacts.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA de {@code tag02_contacto}.
 *
 * <p>La relación con el usuario es la dueña de la FK ({@code fk_id_usuario}):
 * no hay un {@code Integer idUser} duplicado. Los medios se cargan bajo demanda
 * ({@code LAZY}); las consultas que los necesitan usan {@code JOIN FETCH}
 * en el repositorio para evitar el problema N+1.</p>
 * <p>Rúbrica: §3 (un usuario tiene muchos contactos) y §5 (anotaciones JPA/Lombok).</p>
 */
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_usuario", referencedColumnName = "id_usuario", nullable = false)
    private UserJpa user;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String name;

    @Column(name = "tx_primer_apellido", length = 100, nullable = false)
    private String lastName;

    @Column(name = "tx_segundo_apellido", length = 100)
    private String secondLastName;

    @Column(name = "tx_apodo", length = 20, nullable = false)
    private String nickName;

    @OneToMany(mappedBy = "contact", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ContactMethodJpa> methods = new ArrayList<>();

    public static ContactJpa fromEntity(Contact entity) {
        return ContactJpa.builder()
                .id(entity.getId())
                .user(entity.getIdUser() != null
                        ? UserJpa.builder().id(entity.getIdUser()).build() : null)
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
                .idUser(user != null ? user.getId() : null)
                .name(name)
                .lastName(lastName)
                .secondLastName(secondLastName)
                .nickName(nickName)
                .methods(methodList)
                .build();
    }
}
