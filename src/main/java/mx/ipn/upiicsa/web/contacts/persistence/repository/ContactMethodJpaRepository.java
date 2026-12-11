package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContactMethodJpaRepository extends JpaRepository<ContactMethodJpa, Integer> {
    List<ContactMethodJpa> findByIdContactOrderByIdAsc(Integer idContact);
    Optional<ContactMethodJpa> findByIdAndContactIdUser(Integer id, Integer idUser);
    boolean existsByIdAndContactIdUser(Integer id, Integer idUser);
    boolean existsByIdContactAndIdTypeAndValueIgnoreCase(Integer idContact, Integer idType, String value);
    boolean existsByIdContactAndIdTypeAndValueIgnoreCaseAndIdNot(Integer idContact, Integer idType, String value, Integer id);
}
