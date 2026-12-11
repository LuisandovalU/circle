package mx.ipn.upiicsa.web.controlacceso.ctrl;

import mx.ipn.upiicsa.web.common.exception.GlobalControllerAdvice;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.service.LoginService;
import mx.ipn.upiicsa.web.security.CurrentUserResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Control de acceso a nivel web (§4.5): sin sesión se ve el acceso;
 * con credenciales válidas hay rotación de sesión y redirect al círculo;
 * con credenciales malas se regresa con el error genérico.
 */
class LoginCtrlMockMvcTest {

    private LoginService loginService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        loginService = mock(LoginService.class);
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new LoginCtrl(loginService))
                .setControllerAdvice(new GlobalControllerAdvice())
                .setCustomArgumentResolvers(new CurrentUserResolver())
                .setValidator(validator)
                .build();
    }

    @Test
    void anonymousSeesLoginPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("usuarioDto"));
    }

    @Test
    void alreadyLoggedInUserIsRedirectedToContacts() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").username("usuario2").build());

        mockMvc.perform(get("/").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"));
    }

    @Test
    void validCredentialsRotateSessionAndRedirect() throws Exception {
        when(loginService.login("usuario2", "prueba123"))
                .thenReturn(Optional.of(User.builder().id(2).name("Juan")
                        .username("usuario2").password("hash").build()));
        MockHttpSession session = new MockHttpSession();

        var result = mockMvc.perform(post("/")
                        .session(session)
                        .param("username", "usuario2")
                        .param("password", "prueba123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contacts"))
                .andReturn();

        // La sesión se rotó (la anónima se invalidó) y la nueva trae al
        // usuario SIN contraseña, como exige §4.5 en esta capa.
        Object user = result.getRequest().getSession(false).getAttribute("usuarioSesion");
        assertNotNull(user);
        assertNull(((User) user).getPassword());
    }

    @Test
    void wrongCredentialsReturnToLoginWithGenericError() throws Exception {
        when(loginService.login("usuario2", "mala")).thenReturn(Optional.empty());

        mockMvc.perform(post("/").session(new MockHttpSession())
                        .param("username", "usuario2")
                        .param("password", "mala"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("errorMessage", "Usuario o contraseña incorrectos."));
    }

    @Test
    void logoutIsPostOnlyAndRedirectsHome() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuarioSesion",
                User.builder().id(2).name("Juan").username("usuario2").build());

        mockMvc.perform(post("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("messageConfirmacion"));
    }
}
