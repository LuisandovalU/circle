package mx.ipn.upiicsa.web.contacts.service;

import jakarta.persistence.EntityNotFoundException;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactJpaRepository;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactMethodJpaRepository;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactTypeJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Pruebas de la Etapa 2: validación del valor según el tipo de contacto
 * (por nombre del catálogo), propiedad del contacto y control de duplicados.
 */
class ContactMethodsServiceTest {

    private final ContactMethodJpaRepository methodRepository = mock(ContactMethodJpaRepository.class);
    private final ContactTypeJpaRepository typeRepository = mock(ContactTypeJpaRepository.class);
    private final ContactJpaRepository contactRepository = mock(ContactJpaRepository.class);
    private final ContactMethodsService service = new ContactMethodsService(
            methodRepository, typeRepository, contactRepository);

    private ContactTypeJpa type(int id, String name, boolean active) {
        return ContactTypeJpa.builder().id(id).name(name).description(name).active(active).build();
    }

    @BeforeEach
    void setUp() {
        lenient().when(contactRepository.existsByIdAndUserId(10, 7)).thenReturn(true);
        lenient().when(contactRepository.getReferenceById(10)).thenReturn(ContactJpa.builder().id(10).build());
        lenient().when(methodRepository.save(any(ContactMethodJpa.class)))
                .thenAnswer(i -> i.getArgument(0));
    }

    private ContactMethod method(int idType, String value) {
        return ContactMethod.builder().idType(idType).value(value).build();
    }

    @Test
    void createValidEmailSucceedsAndTrimsValue() {
        when(typeRepository.findById(3)).thenReturn(Optional.of(type(3, "Correo electrónico", true)));
        when(methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCase(10, 3, "ana@ejemplo.com"))
                .thenReturn(false);

        ContactMethod created = service.create(10, 7, method(3, "  ana@ejemplo.com "));

        assertEquals("ana@ejemplo.com", created.getValue());
        assertEquals(10, created.getIdContact());
        verify(methodRepository).save(any());
    }

    @Test
    void createInForeignContactIsRejected() {
        when(contactRepository.existsByIdAndUserId(10, 99)).thenReturn(false);

        assertThrows(EntityNotFoundException.class,
                () -> service.create(10, 99, method(3, "ana@ejemplo.com")));
        verify(methodRepository, never()).save(any());
    }

    @Test
    void createInvalidEmailIsRejectedWithSpanishMessage() {
        when(typeRepository.findById(3)).thenReturn(Optional.of(type(3, "Correo electrónico", true)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(10, 7, method(3, "ana-sin-arroba")));

        assertTrue(ex.getMessage().contains("correo"));
        verify(methodRepository, never()).save(any());
    }

    @Test
    void createPhoneWithLettersIsRejected() {
        when(typeRepository.findById(1)).thenReturn(Optional.of(type(1, "Teléfono móvil", true)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(10, 7, method(1, "abc-defg")));

        assertTrue(ex.getMessage().contains("teléfono"));
        verify(methodRepository, never()).save(any());
    }

    @Test
    void createDuplicateSameContactSameTypeSameValueIsRejected() {
        when(typeRepository.findById(3)).thenReturn(Optional.of(type(3, "Correo electrónico", true)));
        when(methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCase(10, 3, "ANA@ejemplo.com"))
                .thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(10, 7, method(3, "ANA@ejemplo.com")));

        assertTrue(ex.getMessage().contains("Ya tienes registrado"));
        verify(methodRepository, never()).save(any());
    }

    @Test
    void createSameValueWithDifferentTypeIsAllowed() {
        // El seed usa el mismo número como Teléfono móvil y como WhatsApp:
        // duplicado solo cuenta si coincide también el tipo.
        when(typeRepository.findById(4)).thenReturn(Optional.of(type(4, "WhatsApp", true)));
        when(methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCase(
                eq(10), eq(4), eq("+52 55 1234 5678"))).thenReturn(false);

        ContactMethod created = service.create(10, 7, method(4, "+52 55 1234 5678"));

        assertEquals(4, created.getIdType());
    }

    @Test
    void createWithInactiveTypeIsRejected() {
        when(typeRepository.findById(6)).thenReturn(Optional.of(type(6, "Fax", false)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.create(10, 7, method(6, "5512345678")));

        assertTrue(ex.getMessage().contains("activo"));
        verify(methodRepository, never()).save(any());
    }

    @Test
    void updateExcludingItselfDoesNotFlagDuplicate() {
        ContactMethodJpa existingJpa = ContactMethodJpa.builder()
                .id(50).contact(ContactJpa.builder().id(10).build())
                .type(ContactTypeJpa.builder().id(3).name("Correo electrónico").build())
                .value("ana@ejemplo.com").build();
        when(methodRepository.findWithTypeByIdAndContactUserId(50, 7)).thenReturn(Optional.of(existingJpa));
        when(typeRepository.findById(3)).thenReturn(Optional.of(type(3, "Correo electrónico", true)));
        when(methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCaseAndIdNot(10, 3, "ana@ejemplo.com", 50))
                .thenReturn(false);

        ContactMethod updated = service.update(50, 10, 7, method(3, "ana@ejemplo.com"));

        assertEquals("ana@ejemplo.com", updated.getValue());
    }

    @Test
    void updateMethodOfAnotherContactThrows() {
        ContactMethodJpa existingJpa = ContactMethodJpa.builder()
                .id(50).contact(ContactJpa.builder().id(10).build())
                .type(ContactTypeJpa.builder().id(3).name("Correo electrónico").build())
                .value("ana@ejemplo.com").build();
        when(methodRepository.findWithTypeByIdAndContactUserId(50, 7)).thenReturn(Optional.of(existingJpa));

        assertThrows(EntityNotFoundException.class,
                () -> service.update(50, 999, 7, method(3, "ana@ejemplo.com")));
        verify(methodRepository, never()).save(any());
    }

    @Test
    void deleteMethodOfAnotherContactIsRejected() {
        ContactMethodJpa existingJpa = ContactMethodJpa.builder()
                .id(50).contact(ContactJpa.builder().id(10).build())
                .type(ContactTypeJpa.builder().id(3).name("Correo electrónico").build())
                .value("ana@ejemplo.com").build();
        when(methodRepository.findWithTypeByIdAndContactUserId(50, 7)).thenReturn(Optional.of(existingJpa));

        assertFalse(service.delete(50, 999, 7));
        verify(methodRepository, never()).deleteById(any());
    }

    @Test
    void deleteOwnMethodInCorrectContactSucceeds() {
        ContactMethodJpa existingJpa = ContactMethodJpa.builder()
                .id(50).contact(ContactJpa.builder().id(10).build())
                .type(ContactTypeJpa.builder().id(3).name("Correo electrónico").build())
                .value("ana@ejemplo.com").build();
        when(methodRepository.findWithTypeByIdAndContactUserId(50, 7)).thenReturn(Optional.of(existingJpa));

        assertTrue(service.delete(50, 10, 7));
        verify(methodRepository).deleteById(50);
    }

    @Test
    void updateOfForeignMethodThrows() {
        when(methodRepository.findWithTypeByIdAndContactUserId(50, 99)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> service.update(50, 10, 99, method(3, "ana@ejemplo.com")));
    }
}
