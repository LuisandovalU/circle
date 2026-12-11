package mx.ipn.upiicsa.web.controlacceso.service;

import mx.ipn.upiicsa.web.common.exception.AccessDeniedException;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Etapa 2/3: un usuario solo puede operar sobre su propia cuenta. */
class UserServiceTest {

    private final UserJpaRepository repository = mock(UserJpaRepository.class);
    private final UserService service =
            new UserService(repository, new BCryptPasswordEncoder());

    private User user(int id) {
        return User.builder().id(id).username("u" + id).build();
    }

    @Test
    void ownAccountIsAllowed() {
        assertDoesNotThrow(() -> service.requireOwnAccount(user(7), 7));
    }

    @Test
    void foreignAccountIsDenied() {
        assertThrows(AccessDeniedException.class,
                () -> service.requireOwnAccount(user(7), 99));
        assertThrows(AccessDeniedException.class,
                () -> service.requireOwnAccount(null, 7));
    }

    @Test
    void changePasswordWithCorrectCurrentSavesNewHash() {
        var encoder = new BCryptPasswordEncoder();
        UserJpa managed = UserJpa.builder().id(1).username("hermes")
                .password(encoder.encode("prueba123")).build();
        when(repository.findById(1)).thenReturn(Optional.of(managed));
        when(repository.save(any(UserJpa.class))).thenAnswer(i -> i.getArgument(0));

        service.changePassword(1, "prueba123", "nuevaClave9");

        // Solo llega el hash nuevo a la BD, jamás el texto plano.
        assertTrue(encoder.matches("nuevaClave9", managed.getPassword()));
        assertFalse(encoder.matches("prueba123", managed.getPassword()));
    }

    @Test
    void changePasswordWithWrongCurrentIsRejectedAndSavesNothing() {
        var encoder = new BCryptPasswordEncoder();
        UserJpa managed = UserJpa.builder().id(1).username("hermes")
                .password(encoder.encode("prueba123")).build();
        when(repository.findById(1)).thenReturn(Optional.of(managed));

        assertThrows(IllegalArgumentException.class,
                () -> service.changePassword(1, "incorrecta", "nuevaClave9"));
        verify(repository, never()).save(any());
    }

    /**
     * Regresión (pérdida real de datos en Azure): editar el nombre NO debe
     * tocar la colección de contactos. La versión vieja (UserBs+UserDao)
     * reconstruía el UserJpa desde el modelo —sin contactos— y el merge con
     * orphanRemoval borraba en cascada todos los contactos del usuario.
     */
    @Test
    void updateNamePreservesContactsCollection() {
        List<ContactJpa> contactos = new ArrayList<>(List.of(
                ContactJpa.builder().id(1).name("Alejandro").build(),
                ContactJpa.builder().id(2).name("Amélie").build()));
        UserJpa managed = UserJpa.builder()
                .id(1).nombre("Hermes").primerApellido("Montes").username("hermes")
                .password("$2a$hash")
                .contacts(contactos)
                .build();
        when(repository.findById(1)).thenReturn(Optional.of(managed));
        when(repository.save(any(UserJpa.class))).thenAnswer(i -> i.getArgument(0));

        User edited = User.builder().id(1).name("Hermes Francisco")
                .lastName("Montes").secondLastName("Casiano").username("hermes").build();
        Optional<User> result = service.update(edited);

        assertTrue(result.isPresent());
        assertEquals("Hermes Francisco", result.get().getName());
        // Se guardó LA MISMA entidad administrada, con su colección intacta.
        verify(repository).save(same(managed));
        assertSame(contactos, managed.getContacts());
        assertEquals(2, managed.getContacts().size());
    }
}
