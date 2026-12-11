package mx.ipn.upiicsa.web.controlacceso.service;

import mx.ipn.upiicsa.web.controlacceso.persistence.entity.PasswordResetTokenJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.PasswordResetTokenJpaRepository;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Flujo «Recuperar contraseña» de la lista oficial del proyecto:
 * el token viaja en claro una vez, en la BD solo vive su hash SHA-256
 * con caducidad, y solo sirve una vez para fijar la contraseña nueva.
 */
class PasswordResetServiceTest {

    private final PasswordResetTokenJpaRepository tokenRepository = mock(PasswordResetTokenJpaRepository.class);
    private final UserJpaRepository userRepository = mock(UserJpaRepository.class);
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final PasswordResetService service =
            new PasswordResetService(tokenRepository, userRepository, encoder);

    private UserJpa user() {
        return UserJpa.builder().id(1).username("hermes")
                .password(encoder.encode("prueba123")).build();
    }

    @Test
    void requestResetForUnknownUserReturnsEmptyAndSavesNothing() {
        when(userRepository.findByUsernameIgnoreCase("nadie")).thenReturn(Optional.empty());

        assertTrue(service.requestReset("nadie").isEmpty());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void requestResetStoresOnlyHashWithExpiryAndReturnsRawToken() {
        when(userRepository.findByUsernameIgnoreCase("hermes")).thenReturn(Optional.of(user()));
        when(tokenRepository.save(any(PasswordResetTokenJpa.class)))
                .thenAnswer(i -> i.getArgument(0));

        Optional<String> raw = service.requestReset("hermes");

        assertTrue(raw.isPresent());
        ArgumentCaptor<PasswordResetTokenJpa> captor = ArgumentCaptor.forClass(PasswordResetTokenJpa.class);
        verify(tokenRepository).save(captor.capture());
        PasswordResetTokenJpa saved = captor.getValue();
        // En la BD jamás va el token en claro: solo su SHA-256 (64 hex).
        assertNotEquals(raw.get(), saved.getTokenHash());
        assertEquals(64, saved.getTokenHash().length());
        assertTrue(saved.getExpiresAt().isAfter(Instant.now()));
        assertTrue(saved.getExpiresAt().isBefore(Instant.now().plus(31, ChronoUnit.MINUTES)));
        assertNull(saved.getUsedAt());
        // Los tokens pendientes anteriores se descartan: uno válido por cuenta.
        verify(tokenRepository).deleteByUserIdAndUsedAtIsNull(1);
    }

    @Test
    void resetPasswordWithValidTokenChangesPasswordAndConsumesToken() {
        UserJpa user = user();
        PasswordResetTokenJpa token = PasswordResetTokenJpa.builder()
                .id(9).user(user).tokenHash("hash-fijo")
                .createdAt(Instant.now()).expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .build();
        when(tokenRepository.findByTokenHashAndUsedAtIsNull(any(String.class)))
                .thenReturn(Optional.of(token));
        when(userRepository.save(any(UserJpa.class))).thenAnswer(i -> i.getArgument(0));
        when(tokenRepository.save(any(PasswordResetTokenJpa.class)))
                .thenAnswer(i -> i.getArgument(0));

        service.resetPassword("token-cualquiera", "nuevaClave9");

        assertTrue(encoder.matches("nuevaClave9", user.getPassword()));
        assertNotNull(token.getUsedAt());
    }

    @Test
    void resetPasswordWithExpiredTokenIsRejected() {
        PasswordResetTokenJpa token = PasswordResetTokenJpa.builder()
                .user(user()).tokenHash("hash-fijo")
                .createdAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build();
        when(tokenRepository.findByTokenHashAndUsedAtIsNull(any(String.class)))
                .thenReturn(Optional.of(token));

        assertThrows(IllegalArgumentException.class,
                () -> service.resetPassword("token-viejo", "nuevaClave9"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void resetPasswordWithUnknownTokenIsRejected() {
        when(tokenRepository.findByTokenHashAndUsedAtIsNull(any(String.class)))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.resetPassword("no-existe", "nuevaClave9"));
        verify(userRepository, never()).save(any());
    }
}
