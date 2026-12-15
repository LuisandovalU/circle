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
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * «Consultar un medio de contacto de un contacto» (lista oficial):
 * el GET propio responde solo si el medio pertenece a ese contacto y el
 * contacto es del usuario en sesión; en cualquier otro caso, redirect
 * con error y sin exponer el medio ajeno (§4.2 + §4.5).
 * También cubre alta/edición/borrado con el error de negocio visible
 * en el formulario (§4.2 + §5 validación).
 */
class ContactMethodsCtrlMockMvcTest {

    private ContactsService contactsService;
    private ContactMethodsService methodsService;
    private MockMvc mockMvc;
    private MockHttpSession session;

    private Contact contacto() {
        return Contact.builder().id(9).idUser(2).name("Ana").lastName("Lopez").nickName("Ani").build();
    }

    private ContactMethod medio() {
        return ContactMethod.builder().id(50).idContact(9).idType(3)
                .value("ana@ejemplo.com")
                .type(ContactType.builder().id(3).name("Correo electrónico").active(true).build())
                .build();
    }

    @BeforeEach
    void setUp() {
        contactsService = mock(ContactsService.class);
        methodsService = mock(ContactMethodsService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        ContactMethodsCtrl controller = new ContactMethodsCtrl(
                contactsService, mock(ContactTypesService.class), methodsService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalControllerAdvice())
                .setCustomArgumentResolvers(new CurrentUserResolver())
                .setValidator(validator)
                .build();
        session = new MockHttpSession();
        session.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").username("usuario2").build());
    }

    @Test
    void ownMethodDetailRenders() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.requireMethodInContact(50, 9, 2)).thenReturn(medio());

        mockMvc.perform(get("/contacts/9/methods/50").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/detail"))
                .andExpect(model().attributeExists("method"))
                .andExpect(model().attributeExists("contact"));
    }

    @Test
    void foreignOrMismatchedMethodIsRedirectedWithError() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.requireMethodInContact(50, 9, 2))
                .thenThrow(new EntityNotFoundException("El medio no pertenece al contacto indicado"));

        mockMvc.perform(get("/contacts/9/methods/50").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"))
                .andExpect(flash().attribute("errorMessage", containsString("no pertenece")));
    }

    @Test
    void newMethodFormRenders() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());

        mockMvc.perform(get("/contacts/9/methods/new").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/form"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    void createValidRedirectsToContactDetail() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.create(eq(9), eq(2), any(ContactMethod.class))).thenReturn(medio());

        mockMvc.perform(post("/contacts/9/methods").session(session)
                        .param("idType", "3").param("value", "ana@ejemplo.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts/9"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    void createBusinessErrorStaysInFormWithVisibleMessage() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.create(eq(9), eq(2), any(ContactMethod.class)))
                .thenThrow(new IllegalArgumentException("El correo electrónico tiene un formato inválido."));

        mockMvc.perform(post("/contacts/9/methods").session(session)
                        .param("idType", "3").param("value", "correo-malo"))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/form"))
                .andExpect(model().attribute("errorMessage", containsString("formato inválido")));
    }

    @Test
    void createInvalidDtoReturnsFormWithFieldErrors() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());

        mockMvc.perform(post("/contacts/9/methods").session(session)
                        .param("idType", "").param("value", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/form"))
                .andExpect(model().attributeHasFieldErrors("methodDto", "value"));
        verify(methodsService, never()).create(any(), any(), any());
    }

    @Test
    void editFormRenders() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.requireMethodInContact(50, 9, 2)).thenReturn(medio());

        mockMvc.perform(get("/contacts/9/methods/50/edit").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/form"))
                .andExpect(model().attribute("isEdit", true));
    }

    @Test
    void updateValidRedirectsToContactDetail() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.update(eq(50), eq(9), eq(2), any(ContactMethod.class))).thenReturn(medio());

        mockMvc.perform(put("/contacts/9/methods/50").session(session)
                        .param("idType", "3").param("value", "ana@ejemplo.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts/9"));
    }

    @Test
    void updateBusinessErrorStaysInForm() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto());
        when(methodsService.update(eq(50), eq(9), eq(2), any(ContactMethod.class)))
                .thenThrow(new IllegalArgumentException("Ya tienes registrado este mismo valor."));

        mockMvc.perform(put("/contacts/9/methods/50").session(session)
                        .param("idType", "3").param("value", "ana@ejemplo.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("methods/form"))
                .andExpect(model().attribute("errorMessage", containsString("Ya tienes registrado")));
    }

    @Test
    void deleteOwnMethodRedirectsToContact() throws Exception {
        when(methodsService.delete(50, 9, 2)).thenReturn(true);

        mockMvc.perform(delete("/contacts/9/methods/50").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts/9"))
                .andExpect(flash().attributeExists("message"));
    }
}
