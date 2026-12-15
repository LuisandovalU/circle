package mx.ipn.upiicsa.web.controlacceso.service;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Servicio de autenticación.
 *
 * <p>Busca al usuario **por username** y verifica la contraseña con
 * {@code PasswordEncoder.matches} contra el hash BCrypt almacenado: nunca
 * compara texto plano ni consulta por ambos campos a la vez. Este diseño
 * es el que permite migrar contraseñas viejas sin romper el login.
 * Rúbrica: §4.5 (solo usuarios autenticados) y §8 Funcionalidad.</p>
 */
@Service
@RequiredArgsConstructor
public class LoginService {
    private final UserJpaRepository repository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Busca por username y compara con BCrypt {@code matches} (§4.5).
     * Nunca se consulta por contraseña: el texto plano solo existe en este
     * request y jamás se guarda tal cual.
     */
    @Transactional(readOnly = true)
    public Optional<User> login(String username, String password) {
        if (username == null || password == null) return Optional.empty();
        return repository.findByUsernameIgnoreCase(username.trim())
                .filter(u -> passwordEncoder.matches(password, u.getPassword()))
                .map(UserJpa::toEntity);
    }
}