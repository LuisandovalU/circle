package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactTypeJpaRepository extends JpaRepository<ContactTypeJpa, Integer> {
    List<ContactTypeJpa> findByActiveTrueOrderByIdAsc();
    List<ContactTypeJpa> findAllByOrderByIdAsc();
}
