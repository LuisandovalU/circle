package mx.ipn.upiicsa.web.contacts.bs;

import mx.ipn.upiicsa.web.contacts.bs.entity.Contact;
import mx.ipn.upiicsa.web.contacts.bs.implementation.ContactsBs;
import mx.ipn.upiicsa.web.contacts.persistence.dao.ContacsDao;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Verifica el requerimiento 4.5: cada usuario solo modifica sus propios contactos. */
class ContactsBsTest {

    private final ContacsDao dao = Mockito.mock(ContacsDao.class);
    private final ContactsBs bs = new ContactsBs(dao);

    private Contact sample() {
        return Contact.builder().name(" Ana ").lastName("Lopez").nickName("Ani").build();
    }

    @Test
    void createAssignsOwnerAndTrimsFields() {
        when(dao.save(any(Contact.class))).thenAnswer(i -> i.getArgument(0));
        Contact created = bs.create(sample(), 7);
        assertEquals(7, created.getIdUser());
        assertEquals("Ana", created.getName());
        assertNull(created.getSecondLastName());
    }

    @Test
    void updateOfForeignContactIsRejected() {
        when(dao.findByIdAndUser(1, 99)).thenReturn(Optional.empty());
        assertTrue(bs.update(1, sample(), 99).isEmpty());
        verify(dao, never()).save(any());
    }

    @Test
    void deleteOfForeignContactIsRejected() {
        when(dao.findByIdAndUser(1, 99)).thenReturn(Optional.empty());
        assertFalse(bs.delete(1, 99));
        verify(dao, never()).deleteById(any());
    }

    @Test
    void deleteOfOwnContactSucceeds() {
        when(dao.findByIdAndUser(1, 7)).thenReturn(Optional.of(sample()));
        assertTrue(bs.delete(1, 7));
        verify(dao).deleteById(1);
    }
}
