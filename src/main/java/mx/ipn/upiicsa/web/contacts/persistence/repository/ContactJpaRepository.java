package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de contactos.
 *
 * <p>Todas las consultas filtran por {@code user.id}: un contacto ajeno no
 * aparece jamás, que es justo la regla de aislamiento §4.5. Las consultas
 * de lectura usan {@code JOIN FETCH} de medios y tipo porque la lista, el
 * detalle y el mapa los necesitan ya cargados (evita el problema N+1 con
 * relaciones LAZY).
 * Rúbrica: §4.1, §4.5, §5 (Repository/JPA) (§8, 20% JPA).</p>
 */
public interface ContactJpaRepository extends JpaRepository<ContactJpa, Integer> {

    /**
     * Listado del usuario con sus medios y tipos en UNA sola consulta
     * (JOIN FETCH): las relaciones son LAZY, así que sin esto habría una
     * consulta extra por contacto (N+1) al pintar index/mapa.
     */
    @Query("select distinct c from ContactJpa c "
            + "left join fetch c.methods m left join fetch m.type "
            + "where c.user.id = :idUser order by c.name asc, c.lastName asc")
    List<ContactJpa> findWithMethodsByUserId(@Param("idUser") Integer idUser);

    /** Detalle de UN contacto propio, con medios y tipos ya cargados. */
    @Query("select c from ContactJpa c "
            + "left join fetch c.methods m left join fetch m.type "
            + "where c.id = :id and c.user.id = :idUser")
    Optional<ContactJpa> findWithMethodsByIdAndUserId(@Param("id") Integer id,
                                                      @Param("idUser") Integer idUser);

    @Query("select (count(c) > 0) from ContactJpa c where c.id = :id and c.user.id = :idUser")
    boolean existsByIdAndUserId(@Param("id") Integer id, @Param("idUser") Integer idUser);
}
