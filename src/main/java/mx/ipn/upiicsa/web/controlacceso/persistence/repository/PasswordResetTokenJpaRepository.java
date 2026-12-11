package mx.ipn.upiicsa.web.controlacceso.persistence.repository;

import mx.ipn.upiicsa.web.controlacceso.persistence.entity.PasswordResetTokenJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de tokens de recuperación.
 *
 * <p>La búsqueda es por el hash del token y solo entre tokens sin usar:
 * un token usado o inexistente devuelve vacío y el servicio rechaza el
 * intento. Al pedir uno nuevo se borran los pendientes del usuario para
 * que siempre haya como máximo un enlace válido por cuenta.
 * Rúbrica: §4.5 (control de acceso) y §5 (Repository).</p>
 */
public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetTokenJpa, Integer> {
    Optional<PasswordResetTokenJpa> findByTokenHashAndUsedAtIsNull(String tokenHash);
    int deleteByUserIdAndUsedAtIsNull(Integer userId);
}
