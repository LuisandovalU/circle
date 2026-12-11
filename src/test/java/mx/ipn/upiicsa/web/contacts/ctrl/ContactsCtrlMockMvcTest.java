package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.persistence.EntityNotFoundException;
import mx.ipn.upiicsa.web.common.exception.GlobalControllerAdvice;
import mx.ipn.upiicsa.web.contacts.model.Contact;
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

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Requisito 4.5 (aislamiento entre usuarios) a nivel controlador:
 * el servicio solo devuelve contactos del usuario en sesión; si el contacto
 * es de otro, el {@code @ControllerAdvice} redirige con mensaje y sin datos.
 * Además cubre el flujo REST completo (§4.1): lista, alta, edición y borrado.
 */
class ContactsCtrlMockMvcTest {

    private ContactsService contactsService;
    private MockMvc mockMvc;
    private MockHttpSession sessionUsuario2;

    private Contact contacto(int id) {
        return Contact.builder().id(id).idUser(2)
                .name("Ana").lastName("Lopez").nickName("Ani").build();
    }

    @BeforeEach
    void setUp() {
        contactsService = mock(ContactsService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        ContactsCtrl controller = new ContactsCtrl(contactsService, mock(ContactTypesService.class));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalControllerAdvice())
                .setCustomArgumentResolvers(new CurrentUserResolver())
                .setValidator(validator)
                .build();

        sessionUsuario2 = new MockHttpSession();
        sessionUsuario2.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").lastName("Pérez").username("usuario2").build());
    }

    @Test
    void userCannotSeeForeignContact() throws Exception {
        when(contactsService.requireByIdAndUser(1, 2))
                .thenThrow(new EntityNotFoundException(
                        "Contacto no encontrado o no pertenece a tu cuenta"));

        mockMvc.perform(get("/contacts/1").session(sessionUsuario2))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"))
                .andExpect(flash().attribute("errorMessage", containsString("no pertenece")));
    }

    @Test
    void userCanSeeOwnContact() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto(9));

        mockMvc.perform(get("/contacts/9").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/detail"))
                .andExpect(model().attributeExists("contact"));
    }

    @Test
    void listGroupsOwnContactsByLetter() throws Exception {
        when(contactsService.getContacts(2)).thenReturn(List.of(contacto(9)));

        mockMvc.perform(get("/contacts").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/index"))
                .andExpect(model().attributeExists("groupedContacts"))
                .andExpect(model().attributeExists("activeTypes"));
    }

    @Test
    void mapShowsOwnContacts() throws Exception {
        when(contactsService.getContacts(2)).thenReturn(List.of(contacto(9)));

        mockMvc.perform(get("/contacts/map").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/map"));
    }

    @Test
    void newFormRenders() throws Exception {
        mockMvc.perform(get("/contacts/new").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/form"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    void createValidRedirectsToNewDetail() throws Exception {
        when(contactsService.create(any(Contact.class), eq(2))).thenReturn(contacto(11));

        mockMvc.perform(post("/contacts").session(sessionUsuario2)
                        .param("name", "Ana").param("lastName", "Lopez")
                        .param("secondLastName", "").param("nickName", "Ani"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts/11"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    void createInvalidReturnsFormWithErrors() throws Exception {
        mockMvc.perform(post("/contacts").session(sessionUsuario2)
                        .param("name", "").param("lastName", "")
                        .param("secondLastName", "").param("nickName", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/form"))
                .andExpect(model().attributeHasFieldErrors("contactDto", "name"))
                .andExpect(model().attributeHasFieldErrors("contactDto", "nickName"));
        verify(contactsService, never()).create(any(), any());
    }

    @Test
    void editFormOfOwnContactRenders() throws Exception {
        when(contactsService.requireByIdAndUser(9, 2)).thenReturn(contacto(9));

        mockMvc.perform(get("/contacts/9/edit").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/form"))
                .andExpect(model().attribute("isEdit", true));
    }

    @Test
    void updateValidRedirectsToDetail() throws Exception {
        when(contactsService.update(eq(9), any(Contact.class), eq(2))).thenReturn(contacto(9));

        mockMvc.perform(put("/contacts/9").session(sessionUsuario2)
                        .param("name", "Ana Maria").param("lastName", "Lopez")
                        .param("secondLastName", "").param("nickName", "Ani"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts/9"));
    }

    @Test
    void updateInvalidReturnsEditForm() throws Exception {
        mockMvc.perform(put("/contacts/9").session(sessionUsuario2)
                        .param("name", "").param("lastName", "Lopez")
                        .param("secondLastName", "").param("nickName", "Ani"))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/form"))
                .andExpect(model().attribute("isEdit", true));
        verify(contactsService, never()).update(any(), any(), any());
    }

    @Test
    void deleteOwnContactRedirectsToList() throws Exception {
        when(contactsService.delete(9, 2)).thenReturn(true);

        mockMvc.perform(delete("/contacts/9").session(sessionUsuario2))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"))
                .andExpect(flash().attributeExists("message"));
    }
}
