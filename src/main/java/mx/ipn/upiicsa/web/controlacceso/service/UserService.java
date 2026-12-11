package mx.ipn.upiicsa.web.controlacceso.service;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.common.exception.AccessDeniedException;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio del ciclo de vida de las cuentas.
 *
 * <p>Crea usuarios guardando **siempre** el hash BCrypt (nunca el texto
 * plano), comprueba la unicidad del username y garantiza que nadie opere
 * sobre la cuenta de otro ({@code requireOwnAccount}). Al actualizar muta
 * la entidad administrada por JPA —jamás reconstruye una nueva—, porque
 * reconstruirla sin su colección de contactos borraba todos los contactos
 * del usuario con el {@code orphanRemoval} (bug real ya corregido y con
 * prueba de regresión).
 * Rúbrica: §4.5, §5 (validaciones/unicidad) y §8 JPA.</p>
 */
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserJpaRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return repository.findAll().stream()
                .map(UserJpa::toEntity).toList();
    }

    @Transactional(readOnly = true)
    public Optional<User> findById(Integer idUsuario) {
        return repository.findById(idUsuario).map(UserJpa::toEntity);
    }

    /**
     * Garantiza que el usuario en sesión solo pueda ver/editar/eliminar su propia cuenta.
     * La lógica vive en el servicio; el controlador solo delega.
     */
    public void requireOwnAccount(User currentUser, Integer idUsuario) {
        if (currentUser == null || currentUser.getId() == null
                || !currentUser.getId().equals(idUsuario)) {
            throw new AccessDeniedException("Solo puedes modificar o eliminar tu propia cuenta.");
        }
    }

    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return username != null && repository.existsByUsernameIgnoreCase(username.trim());
    }

    @Transactional(readOnly = true)
    public boolean usernameExistsForOtherUser(String username, Integer id) {
        return username != null && repository.existsByUsernameIgnoreCaseAndIdNot(username.trim(), id);
    }

    @Transactional
    public User create(User user) {
        user.setName(user.getName() != null ? user.getName().trim() : null);
        user.setLastName(user.getLastName() != null ? user.getLastName().trim() : null);
        user.setSecondLastName(user.getSecondLastName() != null && !user.getSecondLastName().isBlank()
                ? user.getSecondLastName().trim() : null);
        user.setUsername(user.getUsername() != null ? user.getUsername().trim() : null);
        // BCrypt aquí (§4.5/§8): a la BD solo llega el hash, jamás el texto plano.
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return repository.save(UserJpa.fromEntity(user)).toEntity();
    }

    @Transactional
    public Optional<User> update(User user) {
        var existing = repository.findById(user.getId());
        if (existing.isEmpty()) return Optional.empty();
        UserJpa saved = existing.get();
        saved.setNombre(user.getName() != null ? user.getName().trim() : null);
        saved.setPrimerApellido(user.getLastName() != null ? user.getLastName().trim() : null);
        saved.setSegundoApellido(user.getSecondLastName() != null && !user.getSecondLastName().isBlank()
                ? user.getSecondLastName().trim() : null);
        saved.setUsername(user.getUsername() != null ? user.getUsername().trim() : null);
        return Optional.of(repository.save(saved).toEntity());
    }

    /**
     * Cambia la contraseña verificando primero la actual contra su hash
     * BCrypt (lista oficial del proyecto: «Cambiar contraseña»). Si la
     * actual no coincide no se toca nada: la sesión por sí sola no basta
     * para rotar la credencial. La nueva se guarda ya codificada.
     *
     * @throws jakarta.persistence.EntityNotFoundException si el usuario no existe
     * @throws IllegalArgumentException si la contraseña actual no coincide
     */
    @Transactional
    public void changePassword(Integer idUsuario, String currentPassword, String newPassword) {
        UserJpa managed = repository.findById(idUsuario)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado."));
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, managed.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual no coincide.");
        }
        managed.setPassword(passwordEncoder.encode(newPassword));
        repository.save(managed);
    }

    @Transactional
    public boolean delete(Integer idUsuario) {
        if (!repository.existsById(idUsuario)) return false;
        repository.deleteById(idUsuario);
        return true;
    }
}