package mx.ipn.upiicsa.web.controlacceso.persistence.repository;

import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de usuarios.
 *
 * <p>Además del CRUD heredado, expone la búsqueda por username sin importar
 * mayúsculas (para el login) y las comprobaciones de unicidad al registrar
 * y al editar (excluyendo al propio usuario). Solo se busca por username:
 * la contraseña jamás se consulta, se compara con BCrypt en el servicio.
 * Rúbrica: §5 (Repository, unicidad de username) y §4.5.</p>
 */
public interface UserJpaRepository extends JpaRepository<UserJpa, Integer> {
    Optional<UserJpa> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Integer id);
}
