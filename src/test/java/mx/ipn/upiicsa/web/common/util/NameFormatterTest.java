package mx.ipn.upiicsa.web.common.util;

import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactDto;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactMethodDto;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.UserDto;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Una sola implementación de nombre completo/iniciales para modelos y DTOs
 * (antes copiada en 4 clases): cada rama (nulos, blancos, segundo apellido
 * opcional, fallback de iniciales) queda cubierta aquí.
 */
class NameFormatterTest {

    @Test
    void fullNameJoinsAndTrimsParts() {
        assertEquals("Ana Lopez Garcia", NameFormatter.fullNameOf(" Ana ", " Lopez ", " Garcia "));
        assertEquals("Ana Lopez", NameFormatter.fullNameOf("Ana", "Lopez", null));
        assertEquals("Ana Lopez", NameFormatter.fullNameOf("Ana", "Lopez", "  "));
        assertEquals("", NameFormatter.fullNameOf(null, null, null));
        assertEquals("Lopez", NameFormatter.fullNameOf(null, "Lopez", null));
    }

    @Test
    void initialsUseNameAndFirstLastNameOrFallback() {
        assertEquals("AL", NameFormatter.initialsOf("Ana", "Lopez", "C"));
        assertEquals("A", NameFormatter.initialsOf("Ana", null, "C"));
        assertEquals("C", NameFormatter.initialsOf(null, null, "C"));
        assertEquals("U", NameFormatter.initialsOf(" ", "", "U"));
    }

    @Test
    void modelsAndDtosDelegateToSameFormatter() {
        Contact contact = Contact.builder().name("Ana").lastName("Lopez").build();
        ContactDto dto = ContactDto.fromEntity(contact);
        assertEquals("Ana Lopez", contact.getFullName());
        assertEquals(contact.getFullName(), dto.getFullName());
        assertEquals("AL", dto.getInitials());
        assertEquals("A", dto.getFirstLetter());

        User user = User.builder().name("Juan").lastName("Perez").build();
        assertEquals("Juan Perez", user.getFullName());
        assertEquals("JP", user.getInitials());
        assertEquals("Juan Perez", UserDto.fromEntity(user).getFullName());
    }

    @Test
    void firstLetterIgnoresAccentsAndFallsBackToHash() {
        ContactDto accented = ContactDto.builder().name("Álvaro").lastName("Ruiz").build();
        assertEquals("A", accented.getFirstLetter());
        ContactDto symbols = ContactDto.builder().name("123").lastName("Ruiz").build();
        assertEquals("#", symbols.getFirstLetter());
    }

    @Test
    void methodDtoRoundTripsBetweenModelAndForm() {
        ContactMethod model = ContactMethod.builder().id(7).idContact(9).idType(3).value("a@b.com").build();
        ContactMethodDto dto = ContactMethodDto.fromEntity(model);
        assertEquals(model.getValue(), dto.toEntity().getValue());
        assertEquals(9, dto.toEntity().getIdContact());
        assertEquals(3, dto.toEntity().getIdType());
    }
}
