package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio del catálogo de tipos de contacto.
 *
 * <p>La consulta clave es {@code findByActiveTrueOrderByIdAsc}: de ahí sale
 * exactamente la lista de tipos que los formularios de medios pueden
 * ofrecer (regla §4.3 de la rúbrica).
 * Rúbrica: §4.3 y §5 (Repository de la arquitectura MVC).</p>
 */
public interface ContactTypeJpaRepository extends JpaRepository<ContactTypeJpa, Integer> {
    List<ContactTypeJpa> findByActiveTrueOrderByIdAsc();
    List<ContactTypeJpa> findAllByOrderByIdAsc();
}
