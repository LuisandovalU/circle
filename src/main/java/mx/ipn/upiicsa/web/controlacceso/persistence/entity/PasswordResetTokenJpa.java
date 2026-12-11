package mx.ipn.upiicsa.web.controlacceso.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Token de recuperación de contraseña ({@code tag04_token_recuperacion}).
 *
 * <p>Tabla auxiliar de seguridad, fuera del modelo de negocio de la rúbrica
 * (§3): guarda el token <b>hasheado</b> (SHA-256) con caducidad y marca de
 * uso, para que el enlace de recuperación sirva una sola vez y por tiempo
 * limitado. El token en claro solo viaja en el enlace que recibe el usuario.
 * Rúbrica: lista oficial del proyecto («Recuperar contraseña») y §4.5.</p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "tag04_token_recuperacion")
public class PasswordResetTokenJpa {
    @Id
    @SequenceGenerator(name = "tag04_token_recuperacion_id_token_seq", sequenceName = "tag04_token_recuperacion_id_token_seq", allocationSize = 1)
    @GeneratedValue(generator = "tag04_token_recuperacion_id_token_seq", strategy = GenerationType.SEQUENCE)
    @Column(name = "id_token")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_id_usuario", referencedColumnName = "id_usuario", nullable = false)
    private UserJpa user;

    @Column(name = "tx_token_hash", length = 128, nullable = false, unique = true)
    private String tokenHash;

    @Column(name = "ts_creado", nullable = false)
    private Instant createdAt;

    @Column(name = "ts_expira", nullable = false)
    private Instant expiresAt;

    @Column(name = "ts_usado")
    private Instant usedAt;
}
