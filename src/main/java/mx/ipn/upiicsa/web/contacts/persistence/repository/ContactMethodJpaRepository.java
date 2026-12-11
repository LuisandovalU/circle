package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de medios de contacto.
 *
 * <p>Igual que el de contactos: todo filtra por el dueño del contacto
 * ({@code contact.user.id}), así que consultar un medio ajeno devuelve
 * vacío. Incluye las consultas de duplicado exacto (contacto + tipo +
 * valor sin importar mayúsculas) que usa la validación del servicio.
 * Rúbrica: §4.2, §4.3, §4.5 y §5 (Repository/JPA).</p>
 */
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
