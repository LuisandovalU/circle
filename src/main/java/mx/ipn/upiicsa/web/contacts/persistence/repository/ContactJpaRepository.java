package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContactJpaRepository extends JpaRepository<ContactJpa, Integer> {
    List<ContactJpa> findByIdUserOrderByNameAscLastNameAsc(Integer idUser);
    Optional<ContactJpa> findByIdAndIdUser(Integer id, Integer idUser);
    boolean existsByIdAndIdUser(Integer id, Integer idUser);
}
