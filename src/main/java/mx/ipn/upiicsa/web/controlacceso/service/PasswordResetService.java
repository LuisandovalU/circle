package mx.ipn.upiicsa.web.controlacceso.service;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.PasswordResetTokenJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.PasswordResetTokenJpaRepository;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

/**
 * Flujo de recuperación de contraseña por token de un solo uso (§4.5).
 *
 * <p>Al solicitarlo se genera un token aleatorio, se guarda solo su hash
 * SHA-256 con caducidad de 30 minutos y se devuelve el token en claro una
 * única vez (en producción viajaría por correo; en el aula se muestra en
 * pantalla para poder demostrar el flujo). Al canjearlo se verifica
 * vigencia, se codifica la nueva contraseña con BCrypt y el token queda
 * marcado como usado: no sirve dos veces ni para otra cuenta.</p>
 */
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final long TOKEN_VALID_MINUTES = 30;

    private final PasswordResetTokenJpaRepository tokenRepository;
    private final UserJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Crea un token nuevo para el username (si la cuenta existe).
     * Devuelve el token en claro solo para entregarlo al solicitante;
     * si la cuenta no existe devuelve vacío y la UI muestra el mismo
     * mensaje genérico (sin enumerar usuarios).
     */
    @Transactional
    public Optional<String> requestReset(String username) {
        if (username == null || username.isBlank()) return Optional.empty();
        Optional<UserJpa> user = userRepository.findByUsernameIgnoreCase(username.trim());
        if (user.isEmpty()) return Optional.empty();

        // Un solo enlace válido por cuenta: los anteriores se descartan.
        tokenRepository.deleteByUserIdAndUsedAtIsNull(user.get().getId());

        String rawToken = UUID.randomUUID().toString();
        Instant now = Instant.now();
        tokenRepository.save(PasswordResetTokenJpa.builder()
                .user(user.get())
                .tokenHash(sha256Hex(rawToken))
                .createdAt(now)
                .expiresAt(now.plus(TOKEN_VALID_MINUTES, ChronoUnit.MINUTES))
                .build());
        return Optional.of(rawToken);
    }

    /**
     * Canjea un token vigente por una contraseña nueva ya codificada.
     *
     * @throws IllegalArgumentException si el token no existe, ya se usó o expiró
     */
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("El enlace de recuperación no es válido.");
        }
        PasswordResetTokenJpa token = tokenRepository
                .findByTokenHashAndUsedAtIsNull(sha256Hex(rawToken.trim()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "El enlace de recuperación no es válido o ya fue utilizado."));
        if (token.getExpiresAt() == null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("El enlace de recuperación expiró. Solicita uno nuevo.");
        }
        UserJpa user = token.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        token.setUsedAt(Instant.now());
        tokenRepository.save(token);
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
