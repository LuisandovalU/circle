package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.persistence.EntityNotFoundException;
import mx.ipn.upiicsa.web.common.exception.GlobalControllerAdvice;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.model.ContactType;
import mx.ipn.upiicsa.web.contacts.service.ContactMethodsService;
import mx.ipn.upiicsa.web.contacts.service.ContactTypesService;
import mx.ipn.upiicsa.web.contacts.service.ContactsService;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.security.CurrentUserResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * «Consultar un medio de contacto de un contacto» (lista oficial):
 * el GET propio responde solo si el medio pertenece a ese contacto y el
 * contacto es del usuario en sesión; en cualquier otro caso, redirect
 * con error y sin exponer el medio ajeno (§4.2 + §4.5).
 */
class ContactMethodsCtrlMockMvcTest {

    private ContactsService contactsService;
    private ContactMethodsService methodsService;
    private MockMvc mockMvc;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        contactsService = mock(ContactsService.class);
        methodsService = mock(ContactMethodsService.class);
        ContactMethodsCtrl controller = new ContactMethodsCtrl(
                contactsService, mock(ContactTypesService.class), methodsService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalControllerAdvice())
                .setCustomArgumentResolvers(new CurrentUserResolver())
                .build();
        session = new MockHttpSession();
        session.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").username("usuario2").build());
    }

    @Test
    void ownMethodDetailRenders() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2))
                .thenReturn(Contact.builder().id(9).idUser(2).name("Ana").lastName("Lopez").nickName("Ani").build());
        when(methodsService.requireMethodInContact(50, 9, 2))
                .thenReturn(ContactMethod.builder().id(50).idContact(9).idType(3)
                        .value("ana@ejemplo.com")
                        .type(ContactType.builder().id(3).name("Correo electrónico").active(true).build())
                        .build());

        mockMvc.perform(get("/contacts/9/methods/50").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/detail"))
                .andExpect(model().attributeExists("method"))
                .andExpect(model().attributeExists("contact"));
    }

    @Test
    void foreignOrMismatchedMethodIsRedirectedWithError() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2))
                .thenReturn(Contact.builder().id(9).idUser(2).name("Ana").lastName("Lopez").nickName("Ani").build());
        when(methodsService.requireMethodInContact(50, 9, 2))
                .thenThrow(new EntityNotFoundException("El medio no pertenece al contacto indicado"));

        mockMvc.perform(get("/contacts/9/methods/50").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"))
                .andExpect(flash().attribute("errorMessage", containsString("no pertenece")));
    }
}
