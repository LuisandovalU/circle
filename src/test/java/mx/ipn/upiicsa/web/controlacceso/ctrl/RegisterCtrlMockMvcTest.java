package mx.ipn.upiicsa.web.controlacceso.ctrl;

import mx.ipn.upiicsa.web.common.exception.GlobalControllerAdvice;
import mx.ipn.upiicsa.web.controlacceso.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Registro (§5: binding + obligatorios + unicidad de username):
 * formulario válido crea la cuenta, ocupado o incompleto regresa al
 * formulario con errores visibles en el campo.
 */
class RegisterCtrlMockMvcTest {

    private UserService userService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new RegisterCtrl(userService))
                .setControllerAdvice(new GlobalControllerAdvice())
                .setValidator(validator)
                .build();
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder validForm() {
        return post("/register")
                .param("name", "Ana").param("lastName", "Lopez").param("secondLastName", "")
                .param("username", "ana.l").param("password", "claveSegura1");
    }

    @Test
    void showRegisterForm() throws Exception {
        mockMvc.perform(get("/register/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("register/new"))
                .andExpect(model().attributeExists("registerUserDto"));
    }

    @Test
    void validRegistrationCreatesAccountAndRedirectsToLogin() throws Exception {
        when(userService.usernameExists("ana.l")).thenReturn(false);

        mockMvc.perform(validForm())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("messageConfirmacion"));
        verify(userService).create(any());
    }

    @Test
    void duplicateUsernameReturnsFormWithFieldError() throws Exception {
        when(userService.usernameExists("ana.l")).thenReturn(true);

        mockMvc.perform(validForm())
                .andExpect(status().isOk())
                .andExpect(view().name("register/new"))
                .andExpect(model().attributeHasFieldErrors("registerUserDto", "username"));
        verify(userService, never()).create(any());
    }

    @Test
    void blankRequiredFieldsReturnFormWithErrors() throws Exception {
        mockMvc.perform(post("/register")
                        .param("name", "").param("lastName", "")
                        .param("username", "ana.l").param("password", "claveSegura1"))
                .andExpect(status().isOk())
                .andExpect(view().name("register/new"))
                .andExpect(model().attributeHasFieldErrors("registerUserDto", "name"))
                .andExpect(model().attributeHasFieldErrors("registerUserDto", "lastName"));
        verify(userService, never()).create(any());
    }
}
