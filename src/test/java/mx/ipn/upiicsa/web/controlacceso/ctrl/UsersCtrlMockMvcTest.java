package mx.ipn.upiicsa.web.controlacceso.ctrl;

import mx.ipn.upiicsa.web.common.exception.AccessDeniedException;
import mx.ipn.upiicsa.web.common.exception.GlobalControllerAdvice;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.service.UserService;
import mx.ipn.upiicsa.web.security.CurrentUserResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Mi cuenta (§4.5): la lista muestra solo al usuario de la sesión, tocar
 * la cuenta ajena lo rechaza el servicio y cambiar contraseña exige la
 * confirmación coincidente antes de delegar.
 */
class UsersCtrlMockMvcTest {

    private UserService userService;
    private MockMvc mockMvc;
    private MockHttpSession sessionUsuario2;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new UsersCtrl(userService))
                .setControllerAdvice(new GlobalControllerAdvice())
                .setCustomArgumentResolvers(new CurrentUserResolver())
                .setValidator(validator)
                .build();
        sessionUsuario2 = new MockHttpSession();
        sessionUsuario2.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").lastName("Perez").username("usuario2").build());
    }

    @Test
    void indexShowsOnlyOwnAccount() throws Exception {
        mockMvc.perform(get("/users").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("users/index"))
                .andExpect(model().attribute("personas",
                        org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void editingForeignAccountIsDeniedByService() throws Exception {
        doThrow(new AccessDeniedException("Solo puedes modificar o eliminar tu propia cuenta."))
                .when(userService).requireOwnAccount(any(), eq(1));

        mockMvc.perform(get("/users/1/edit").session(sessionUsuario2))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"));
    }

    @Test
    void ownChangePasswordPageRenders() throws Exception {
        mockMvc.perform(get("/users/2/password").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("users/password"))
                .andExpect(model().attributeExists("changePasswordDto"));
    }

    @Test
    void mismatchedConfirmationReturnsFormWithError() throws Exception {
        mockMvc.perform(put("/users/2/password").session(sessionUsuario2)
                        .param("currentPassword", "prueba123")
                        .param("newPassword", "nuevaClave9")
                        .param("confirmPassword", "otraClave9"))
                .andExpect(status().isOk())
                .andExpect(view().name("users/password"))
                .andExpect(model().attributeHasFieldErrors("changePasswordDto", "confirmPassword"));
        verify(userService, never()).changePassword(any(), any(), any());
    }

    @Test
    void matchingConfirmationDelegatesAndRedirects() throws Exception {
        mockMvc.perform(put("/users/2/password").session(sessionUsuario2)
                        .param("currentPassword", "prueba123")
                        .param("newPassword", "nuevaClave9")
                        .param("confirmPassword", "nuevaClave9"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"))
                .andExpect(flash().attributeExists("message"));
        verify(userService).changePassword(2, "prueba123", "nuevaClave9");
    }

    @Test
    void ownEditFormRenders() throws Exception {
        when(userService.findById(2)).thenReturn(java.util.Optional.of(
                User.builder().id(2).name("Juan").lastName("Perez").username("usuario2").build()));

        mockMvc.perform(get("/users/2/edit").session(sessionUsuario2))
                .andExpect(status().isOk())
                .andExpect(view().name("users/edit"))
                .andExpect(model().attributeExists("userDto"));
    }

    @Test
    void updateValidRefreshesSessionAndRedirects() throws Exception {
        when(userService.usernameExistsForOtherUser("juan.p", 2)).thenReturn(false);
        when(userService.update(org.mockito.ArgumentMatchers.any())).thenReturn(java.util.Optional.of(
                User.builder().id(2).name("Juan").lastName("Perez").username("juan.p").build()));

        mockMvc.perform(put("/users/2").session(sessionUsuario2)
                        .param("name", "Juan").param("lastName", "Perez")
                        .param("secondLastName", "").param("username", "juan.p"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/users"))
                .andExpect(flash().attributeExists("message"));
    }

    @Test
    void updateWithDuplicateUsernameReturnsEditForm() throws Exception {
        when(userService.usernameExistsForOtherUser("ocupado", 2)).thenReturn(true);

        mockMvc.perform(put("/users/2").session(sessionUsuario2)
                        .param("name", "Juan").param("lastName", "Perez")
                        .param("secondLastName", "").param("username", "ocupado"))
                .andExpect(status().isOk())
                .andExpect(view().name("users/edit"))
                .andExpect(model().attributeHasFieldErrors("userDto", "username"));
    }

    @Test
    void deleteOwnAccountInvalidatesAndRedirectsHome() throws Exception {
        when(userService.delete(2)).thenReturn(true);

        mockMvc.perform(delete("/users/2").session(sessionUsuario2))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("messageConfirmacion"));
    }
}
