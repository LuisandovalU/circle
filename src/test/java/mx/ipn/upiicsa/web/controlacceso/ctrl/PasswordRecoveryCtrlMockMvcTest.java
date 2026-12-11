package mx.ipn.upiicsa.web.controlacceso.ctrl;

import mx.ipn.upiicsa.web.common.exception.GlobalControllerAdvice;
import mx.ipn.upiicsa.web.controlacceso.service.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Recuperación (§4.5 + lista oficial): pedir enlace muestra mensaje
 * genérico (y el enlace solo en la demostración de aula); canjear con
 * confirmación coincidente delega y redirige al acceso.
 */
class PasswordRecoveryCtrlMockMvcTest {

    private PasswordResetService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(PasswordResetService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new PasswordRecoveryCtrl(service))
                .setControllerAdvice(new GlobalControllerAdvice())
                .setValidator(validator)
                .build();
    }

    @Test
    void showForgotForm() throws Exception {
        mockMvc.perform(get("/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("recovery/forgot"));
    }

    @Test
    void requestResetGeneratesLinkForDemo() throws Exception {
        when(service.requestReset("hermes")).thenReturn(Optional.of("tok-abc"));

        mockMvc.perform(post("/forgot-password").param("username", "hermes"))
                .andExpect(status().isOk())
                .andExpect(view().name("recovery/forgot"))
                .andExpect(model().attribute("resetLink", "/reset-password?token=tok-abc"));
    }

    @Test
    void requestResetUnknownUserStillGenericMessage() throws Exception {
        when(service.requestReset("nadie")).thenReturn(Optional.empty());

        mockMvc.perform(post("/forgot-password").param("username", "nadie"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeDoesNotExist("resetLink"));
    }

    @Test
    void showResetFormCarriesToken() throws Exception {
        mockMvc.perform(get("/reset-password").param("token", "tok-abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("recovery/reset"));
    }

    @Test
    void resetWithMismatchReturnsFormError() throws Exception {
        mockMvc.perform(post("/reset-password")
                        .param("token", "tok-abc")
                        .param("newPassword", "nuevaClave9")
                        .param("confirmPassword", "otraClave9"))
                .andExpect(status().isOk())
                .andExpect(view().name("recovery/reset"))
                .andExpect(model().attributeHasFieldErrors("resetDto", "confirmPassword"));
        verify(service, never()).resetPassword(any(), any());
    }

    @Test
    void resetWithInvalidTokenShowsErrorFromService() throws Exception {
        doThrow(new IllegalArgumentException("El enlace ya expiró."))
                .when(service).resetPassword(any(), any());

        mockMvc.perform(post("/reset-password")
                        .param("token", "viejo")
                        .param("newPassword", "nuevaClave9")
                        .param("confirmPassword", "nuevaClave9"))
                .andExpect(status().isOk())
                .andExpect(view().name("recovery/reset"))
                .andExpect(model().attributeHasFieldErrors("resetDto", "token"));
    }

    @Test
    void resetSuccessRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/reset-password")
                        .param("token", "tok-abc")
                        .param("newPassword", "nuevaClave9")
                        .param("confirmPassword", "nuevaClave9"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("messageConfirmacion"));
    }
}
