package mx.ipn.upiicsa.web.contacts.service;

import jakarta.persistence.EntityNotFoundException;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactJpaRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ContactsServiceTest {

    private final ContactJpaRepository repository = mock(ContactJpaRepository.class);
    private final ContactsService service = new ContactsService(repository);

    private Contact sample() {
        return Contact.builder().name(" Ana ").lastName("Lopez").nickName("Ani").build();
    }

    @Test
    void createAssignsOwnerAndTrimsFields() {
        when(repository.save(any(ContactJpa.class))).thenAnswer(i -> i.getArgument(0));
        Contact created = service.create(sample(), 7);
        assertEquals(7, created.getIdUser());
        assertEquals("Ana", created.getName());
        assertNull(created.getSecondLastName());
    }

    @Test
    void requireByIdAndUserOfForeignContactThrows() {
        when(repository.findWithMethodsByIdAndUserId(1, 99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.requireByIdAndUser(1, 99));
    }

    @Test
    void updateOfForeignContactThrows() {
        when(repository.findWithMethodsByIdAndUserId(1, 99)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.update(1, sample(), 99));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteOfForeignContactIsRejected() {
        when(repository.existsByIdAndUserId(1, 99)).thenReturn(false);
        assertFalse(service.delete(1, 99));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteOfOwnContactSucceeds() {
        when(repository.existsByIdAndUserId(1, 7)).thenReturn(true);
        assertTrue(service.delete(1, 7));
        verify(repository).deleteById(1);
    }
}