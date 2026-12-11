package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContactMethodJpaRepository extends JpaRepository<ContactMethodJpa, Integer> {

    /** Medios de un contacto con su tipo cargado (JOIN FETCH, una consulta). */
    @Query("select m from ContactMethodJpa m join fetch m.type "
            + "where m.contact.id = :idContact order by m.id asc")
    List<ContactMethodJpa> findWithTypeByContactId(@Param("idContact") Integer idContact);

    /**
     * Un medio filtrando por dueño del contacto: si pertenece a otro usuario
     * la consulta no devuelve nada (aislamiento entre usuarios, requisito 4.5).
     */
    @Query("select m from ContactMethodJpa m join fetch m.type "
            + "where m.id = :id and m.contact.user.id = :idUser")
    Optional<ContactMethodJpa> findWithTypeByIdAndContactUserId(@Param("id") Integer id,
                                                                 @Param("idUser") Integer idUser);

    /** Duplicado exacto (contacto + tipo + valor sin distinguir mayúsculas). */
    boolean existsByContactIdAndTypeIdAndValueIgnoreCase(Integer idContact, Integer idType, String value);

    boolean existsByContactIdAndTypeIdAndValueIgnoreCaseAndIdNot(Integer idContact, Integer idType,
                                                                   String value, Integer id);
}
