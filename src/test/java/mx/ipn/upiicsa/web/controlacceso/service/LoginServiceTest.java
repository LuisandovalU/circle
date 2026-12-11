package mx.ipn.upiicsa.web.controlacceso.service;

import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Etapa 1: las contraseñas nunca se guardan ni se comparan en texto plano;
 * el login busca por username y verifica con {@code PasswordEncoder.matches}.
 */
class LoginServiceTest {

    private final UserJpaRepository repository = mock(UserJpaRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final LoginService service = new LoginService(repository, encoder);

    private UserJpa storedUserWithPassword(String plainPassword) {
        return UserJpa.builder()
                .id(1).nombre("Hermes").primerApellido("Montes")
                .username("hermes").password(encoder.encode(plainPassword))
                .build();
    }

    @Test
    void storedHashIsNotPlainTextAndMatches() {
        String hash = encoder.encode("prueba123");

        assertNotEquals("prueba123", hash);
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(encoder.matches("prueba123", hash));
        assertFalse(encoder.matches("otra-clave", hash));
    }

    @Test
    void loginWithCorrectPasswordSucceeds() {
        when(repository.findByUsernameIgnoreCase("hermes"))
                .thenReturn(Optional.of(storedUserWithPassword("prueba123")));

        Optional<User> result = service.login("hermes", "prueba123");

        assertTrue(result.isPresent());
        assertEquals("hermes", result.get().getUsername());
    }

    @Test
    void loginWithWrongPasswordFails() {
        when(repository.findByUsernameIgnoreCase("hermes"))
                .thenReturn(Optional.of(storedUserWithPassword("prueba123")));

        assertTrue(service.login("hermes", "incorrecta").isEmpty());
    }

    @Test
    void loginWithUnknownUserOrNullsFails() {
        when(repository.findByUsernameIgnoreCase("nadie")).thenReturn(Optional.empty());

        assertTrue(service.login("nadie", "prueba123").isEmpty());
        assertTrue(service.login(null, "prueba123").isEmpty());
        assertTrue(service.login("hermes", null).isEmpty());
    }
}
