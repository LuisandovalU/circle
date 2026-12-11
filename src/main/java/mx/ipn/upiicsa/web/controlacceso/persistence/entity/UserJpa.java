package mx.ipn.upiicsa.web.controlacceso.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.controlacceso.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA de {@code tag01_usuario}.
 *
 * <p>Dueña de la relación con sus contactos ({@code @OneToMany} con
 * cascade y {@code orphanRemoval}: si se elimina la cuenta, se eliminan sus
 * contactos y medios en cascada, pero **nunca** al revés: editar un campo
 * escalar no toca la colección porque el servicio muta la entidad
 * administrada). El {@code username} es único en BD.
 * Rúbrica: §3 (un usuario tiene muchos contactos), §5 (JPA) y §4.5.</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "tag01_usuario")
public class UserJpa {
    @Id
    @SequenceGenerator(name = "tag01_usuario_id_usuario_seq", sequenceName = "tag01_usuario_id_usuario_seq", allocationSize = 1)
    @GeneratedValue(generator = "tag01_usuario_id_usuario_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id_usuario")
    private Integer id;

    @Column(name = "tx_nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "tx_primer_apellido", length = 100, nullable = false)
    private String primerApellido;

    @Column(name = "tx_segundo_apellido", length = 100)
    private String segundoApellido;

    @Column(name = "tx_username", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "tx_password", length = 256, nullable = false)
    private String password;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ContactJpa> contacts = new ArrayList<>();

    public static UserJpa fromEntity(User entity) {
        return UserJpa.builder()
                .id(entity.getId())
                .nombre(entity.getName())
                .primerApellido(entity.getLastName())
                .segundoApellido(entity.getSecondLastName())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .build();
    }

    public User toEntity() {
        return User.builder()
                .id(id)
                .name(nombre)
                .lastName(primerApellido)
                .secondLastName(segundoApellido)
                .username(username)
                .password(password)
                .build();
    }
}
