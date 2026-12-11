package mx.ipn.upiicsa.web.contacts.service;

import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactTypeJpaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** §4.3: el catálogo que la UI muestra sale de findActive (st_activo=true). */
class ContactTypesServiceTest {

    private final ContactTypeJpaRepository repository = mock(ContactTypeJpaRepository.class);
    private final ContactTypesService service = new ContactTypesService(repository);

    @Test
    void findActiveDelegatesToRepositoryFilter() {
        when(repository.findByActiveTrueOrderByIdAsc()).thenReturn(List.of(
                ContactTypeJpa.builder().id(1).name("Teléfono móvil").description("Celular").active(true).build()));

        var active = service.findActive();

        assertEquals(1, active.size());
        assertEquals("Teléfono móvil", active.get(0).getName());
        assertTrue(active.get(0).getActive());
    }

    @Test
    void findByIdPresentAndAbsent() {
        when(repository.findById(3)).thenReturn(Optional.of(
                ContactTypeJpa.builder().id(3).name("Correo electrónico").description("Correo").active(true).build()));
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertEquals("Correo electrónico", service.findById(3).orElseThrow().getName());
        assertTrue(service.findById(99).isEmpty());
    }
}
