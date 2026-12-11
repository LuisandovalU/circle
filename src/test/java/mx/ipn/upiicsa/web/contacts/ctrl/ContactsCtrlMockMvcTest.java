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

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Requisito 4.5 (aislamiento entre usuarios) a nivel controlador:
 * el servicio solo devuelve contactos del usuario en sesión; si el contacto
 * es de otro, el {@code @ControllerAdvice} redirige con mensaje y sin datos.
 */
class ContactsCtrlMockMvcTest {

    private ContactsService contactsService;
    private MockMvc mockMvc;
    private MockHttpSession sessionUsuario2;

    @BeforeEach
    void setUp() {
        contactsService = mock(ContactsService.class);
        ContactsCtrl controller = new ContactsCtrl(contactsService, mock(ContactTypesService.class));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalControllerAdvice())
                .setCustomArgumentResolvers(new CurrentUserResolver())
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
        when(contactsService.requireByIdAndUser(9, 2))
                .thenReturn(Contact.builder().id(9).idUser(2)
                        .name("Ana").lastName("Lopez").nickName("Ani").build());

        mockMvc.perform(get("/contacts/9").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("contacts/detail"))
                .andExpect(model().attributeExists("contact"));
    }
}
