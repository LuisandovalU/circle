package mx.ipn.upiicsa.web.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * §4.5 a nivel filtro: lo público y lo estático pasa; lo privado sin
 * sesión retrocede al acceso; lo privado con sesión pasa y sin caché
 * (el botón atrás no muestra páginas privadas tras cerrar sesión).
 */
class AuthenticationFilterTest {

    private final AuthenticationFilter filter = new AuthenticationFilter();

    private MockHttpServletRequest request(String uri) {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", uri);
        req.setRequestURI(uri);
        return req;
    }

    @Test
    void publicAndStaticPathsPassWithoutSession() throws Exception {
        for (String uri : new String[]{"/", "/;jsessionid=ABC123DEF", "/register/new", "/forgot-password", "/css/bootstrap.min.css"}) {
            MockHttpServletRequest req = request(uri);
            MockHttpServletResponse res = new MockHttpServletResponse();
            AtomicBoolean called = new AtomicBoolean(false);

            filter.doFilter(req, res, (r, s) -> called.set(true));

            assertTrue(called.get(), uri);
        }
    }

    @Test
    void privatePathWithoutSessionRedirectsToLogin() throws Exception {
        MockHttpServletRequest req = request("/contacts");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> called.set(true));

        assertFalse(called.get());
        assertEquals("/", res.getRedirectedUrl());
    }

    @Test
    void privatePathWithSessionPassesWithNoCacheHeaders() throws Exception {
        MockHttpServletRequest req = request("/contacts");
        // MockHttpSession sin atributo usuarioSesion tambien debe retroceder
        req.setSession(new MockHttpSession());
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> called.set(true));
        assertFalse(called.get());

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("usuarioSesion", new Object());
        req.setSession(session);
        MockHttpServletResponse res2 = new MockHttpServletResponse();
        filter.doFilter(req, res2, (r, s) -> called.set(true));

        assertTrue(called.get());
        assertEquals("no-cache, no-store, must-revalidate", res2.getHeader("Cache-Control"));
    }

    @Test
    void apiWithoutSessionReturns401JsonInsteadOfRedirect() throws Exception {
        MockHttpServletRequest req = request("/api/contacts");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> called.set(true));

        assertFalse(called.get());
        assertEquals(401, res.getStatus());
        assertTrue(res.getContentAsString().contains("No autenticado"));
    }
}
