package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.persistence.EntityNotFoundException;
import mx.ipn.upiicsa.web.common.exception.ApiExceptionHandler;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.service.ContactMethodsService;
import mx.ipn.upiicsa.web.contacts.service.ContactsService;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.security.CurrentUserResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * API REST JSON (§4.1/§4.2 + lista oficial «API rest»): misma lógica de
 * servicios que la web, respuestas JSON y errores JSON (404 sin filtrar
 * datos ajenos, 400 con campos cuando la validación o el formato fallan).
 */
class ContactsApiCtrlMockMvcTest {

    private ContactsService contactsService;
    private ContactMethodsService methodsService;
    private MockMvc mockMvc;
    private MockHttpSession session;

    private Contact contacto(int id) {
        return Contact.builder().id(id).idUser(2).name("Ana").lastName("Lopez").nickName("Ani").build();
    }

    @BeforeEach
    void setUp() {
        contactsService = mock(ContactsService.class);
        methodsService = mock(ContactMethodsService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new ContactsApiCtrl(contactsService, methodsService))
                .setControllerAdvice(new ApiExceptionHandler())
                .setCustomArgumentResolvers(new CurrentUserResolver())
                .setValidator(validator)
                .build();
        session = new MockHttpSession();
        session.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").username("usuario2").build());
    }

    @Test
    void listReturnsOwnContactsAsJson() throws Exception {
        when(contactsService.getContacts(2)).thenReturn(List.of(contacto(9)));

        mockMvc.perform(get("/api/contacts").session(session))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].name").value("Ana"))
                .andExpect(jsonPath("$[0].idUser").value(2));
    }

    @Test
    void createReturns201WithCreatedContact() throws Exception {
        when(contactsService.create(any(Contact.class), eq(2))).thenReturn(contacto(9));

        mockMvc.perform(post("/api/contacts").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ana\",\"lastName\":\"Lopez\",\"nickName\":\"Ani\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9));
    }

    @Test
    void createInvalidReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/contacts").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"lastName\":\"\",\"nickName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Datos inválidos"))
                .andExpect(jsonPath("$.fields.name").exists());
        verify(contactsService, never()).create(any(), any());
    }

    @Test
    void foreignContactReturns404JsonWithoutData() throws Exception {
        when(contactsService.requireByIdAndUser(1, 2))
                .thenThrow(new EntityNotFoundException("Contacto no encontrado o no pertenece a tu cuenta"));

        mockMvc.perform(get("/api/contacts/1").session(session))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value(containsString("no pertenece")));
    }

    @Test
    void methodDetailReturnsOwnMethodAsJson() throws Exception {
        when(methodsService.requireMethodInContact(50, 9, 2))
                .thenReturn(ContactMethod.builder().id(50).idContact(9).idType(3).value("ana@ejemplo.com").build());

        mockMvc.perform(get("/api/contacts/9/methods/50").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value("ana@ejemplo.com"));
    }

    @Test
    void methodCreateWithBadFormatReturns400Json() throws Exception {
        when(methodsService.create(eq(9), eq(2), any(ContactMethod.class)))
                .thenThrow(new IllegalArgumentException("El correo electrónico tiene un formato inválido."));

        mockMvc.perform(post("/api/contacts/9/methods").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idType\":3,\"value\":\"correo-malo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(containsString("formato inválido")));
    }

    @Test
    void methodUpdateWithMismatchedContactReturns404Json() throws Exception {
        when(methodsService.update(eq(50), eq(999), eq(2), any(ContactMethod.class)))
                .thenThrow(new EntityNotFoundException("El medio no pertenece al contacto indicado"));

        mockMvc.perform(put("/api/contacts/999/methods/50").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idType\":3,\"value\":\"ana@ejemplo.com\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(containsString("no pertenece")));
    }

    @Test
    void deleteOwnReturns204AndForeignReturns404() throws Exception {
        when(contactsService.delete(9, 2)).thenReturn(true);
        when(contactsService.delete(1, 2)).thenReturn(false);

        mockMvc.perform(delete("/api/contacts/9").session(session))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/contacts/1").session(session))
                .andExpect(status().isNotFound());
    }
}
