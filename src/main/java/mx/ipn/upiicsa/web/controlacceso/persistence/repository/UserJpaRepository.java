package mx.ipn.upiicsa.web.controlacceso.persistence.repository;

import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserJpa, Integer> {
    Optional<UserJpa> findByUsernameAndPassword(String username, String password);
    Optional<UserJpa> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Integer id);
}
