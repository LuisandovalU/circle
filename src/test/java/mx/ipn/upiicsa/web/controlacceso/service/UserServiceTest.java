package mx.ipn.upiicsa.web.controlacceso.service;

import mx.ipn.upiicsa.web.common.exception.AccessDeniedException;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** Etapa 2/3: un usuario solo puede operar sobre su propia cuenta. */
class UserServiceTest {

    private final UserService service =
            new UserService(mock(UserJpaRepository.class), new BCryptPasswordEncoder());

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
}
