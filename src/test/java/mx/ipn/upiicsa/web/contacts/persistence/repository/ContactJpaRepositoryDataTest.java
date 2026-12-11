package mx.ipn.upiicsa.web.contacts.persistence.repository;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.entity.UserJpa;
import mx.ipn.upiicsa.web.controlacceso.persistence.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Persistencia real contra BD (H2 en memoria): relaciones JPA, JOIN FETCH y
 * el aislamiento §4.5 a nivel de consulta, sin mocks.
 * Rúbrica: §3 (modelo), §5 (JPA) — único renglón que las pruebas unitarias
 * con mocks no pueden demostrar.
 */
@DataJpaTest
class ContactJpaRepositoryDataTest {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private UserJpaRepository userRepository;
    @Autowired
    private ContactJpaRepository contactRepository;
    @Autowired
    private ContactMethodJpaRepository methodRepository;
    @Autowired
    private ContactTypeJpaRepository typeRepository;

    private UserJpa hermes;
    private UserJpa usuario2;
    private ContactJpa contactoHermes;
    private Integer medioId;

    @BeforeEach
    void setUp() {
        hermes = userRepository.save(UserJpa.builder()
                .nombre("Hermes").primerApellido("Montes").username("hermes").password("hash").build());
        usuario2 = userRepository.save(UserJpa.builder()
                .nombre("Juan").primerApellido("Perez").username("usuario2").password("hash").build());
        ContactTypeJpa correo = typeRepository.save(ContactTypeJpa.builder()
                .name("Correo electrónico").description("Correo").active(true).build());

        contactoHermes = contactRepository.save(ContactJpa.builder()
                .user(hermes).name("Alejandro").lastName("Mendoza").nickName("Alex").build());
        medioId = methodRepository.save(ContactMethodJpa.builder()
                .contact(contactoHermes).type(correo).value("alejandro@ipn.mx").build()).getId();
        contactRepository.save(ContactJpa.builder()
                .user(usuario2).name("Laura").lastName("Sanchez").nickName("Lau").build());
        // Cada request real abre un contexto de persistencia nuevo: se limpia
        // el de la siembra para consultar/borrar con las colecciones frescas
        // desde la BD, igual que hace el servicio en producción.
        em.flush();
        em.clear();
    }

    @Test
    void findWithMethodsReturnsOwnContactWithMethodsAndTypeLoaded() {
        Optional<ContactJpa> found = contactRepository
                .findWithMethodsByIdAndUserId(contactoHermes.getId(), hermes.getId());

        assertTrue(found.isPresent());
        assertEquals(1, found.get().getMethods().size());
        assertEquals("Correo electrónico", found.get().getMethods().get(0).getType().getName());
        assertEquals(hermes.getId(), found.get().getUser().getId());
    }

    @Test
    void foreignContactIsInvisibleEvenWithRealDatabase() {
        assertTrue(contactRepository
                .findWithMethodsByIdAndUserId(contactoHermes.getId(), usuario2.getId()).isEmpty());
        assertTrue(methodRepository
                .findWithTypeByIdAndContactUserId(
                        medioId, usuario2.getId()).isEmpty());
    }

    @Test
    void listByUserReturnsOnlyHisContacts() {
        var deHermes = contactRepository.findWithMethodsByUserId(hermes.getId());
        var deUsuario2 = contactRepository.findWithMethodsByUserId(usuario2.getId());

        assertEquals(1, deHermes.size());
        assertEquals("Alejandro", deHermes.get(0).getName());
        assertEquals(1, deUsuario2.size());
        assertEquals("Laura", deUsuario2.get(0).getName());
    }

    @Test
    void duplicateDetectionIsCaseInsensitiveAgainstDatabase() {
        ContactTypeJpa correo = typeRepository.findByActiveTrueOrderByIdAsc().get(0);

        assertTrue(methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCase(
                contactoHermes.getId(), correo.getId(), "ALEJANDRO@IPN.MX"));
        assertFalse(methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCase(
                contactoHermes.getId(), correo.getId(), "otro@ipn.mx"));
    }

    @Test
    void deletingContactCascadesToItsMethods() {
        Integer methodId = medioId;

        ContactJpa fresco = contactRepository.findById(contactoHermes.getId()).orElseThrow();
        contactRepository.delete(fresco);
        contactRepository.flush();

        assertTrue(methodRepository.findById(methodId).isEmpty());
        assertEquals(1, contactRepository.findWithMethodsByUserId(usuario2.getId()).size());
    }
}
