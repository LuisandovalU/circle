package mx.ipn.upiicsa.web.security;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * El filtro CSRF deja pasar GET y estáticos, y exige el token de la sesión
 * en toda petición mutante: sin token o con token ajeno responde 403 y el
 * controlador nunca se ejecuta.
 */
class CsrfFilterTest {

    private final CsrfFilter filter = new CsrfFilter();

    private AtomicBoolean chainCalled() {
        return new AtomicBoolean(false);
    }

    private FilterChain chain(AtomicBoolean called) {
        return (req, res) -> called.set(true);
    }

    @Test
    void getRequestPassesWithoutToken() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/contacts");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertTrue(called.get());
        assertEquals(200, res.getStatus());
    }

    @Test
    void postWithoutTokenIsForbidden() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/contacts");
        req.getSession(true);
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertFalse(called.get());
        assertEquals(403, res.getStatus());
    }

    @Test
    void postWithSessionTokenPasses() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/contacts/1");
        req.addParameter("_method", "DELETE");
        MockHttpSession session = new MockHttpSession();
        String token = CsrfFilter.tokenFor(session);
        req.setSession(session);
        req.addParameter("_csrf", token);
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertTrue(called.get());
    }

    @Test
    void postWithWrongTokenIsForbidden() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/contacts");
        MockHttpSession session = new MockHttpSession();
        CsrfFilter.tokenFor(session);
        req.setSession(session);
        req.addParameter("_csrf", "token-de-otro-sitio");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertFalse(called.get());
        assertEquals(403, res.getStatus());
    }

    @Test
    void jsessionidMatrixParamIsStrippedBeforeChain() throws Exception {
        // Primera visita del navegador: Tomcat reescribe la acción del form
        // como "/;jsessionid=..." y Spring no matchea @PostMapping("/").
        // El filtro entrega la URI limpia al resto de la cadena.
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/;jsessionid=ABC123");
        req.setRequestURI("/;jsessionid=ABC123");
        MockHttpSession session = new MockHttpSession();
        req.setSession(session);
        req.addParameter("_csrf", CsrfFilter.tokenFor(session));
        MockHttpServletResponse res = new MockHttpServletResponse();
        StringBuilder seenUri = new StringBuilder();

        filter.doFilter(req, res, (r, s) -> seenUri.append(((jakarta.servlet.http.HttpServletRequest) r).getRequestURI()));

        assertEquals("/", seenUri.toString());
        assertEquals(200, res.getStatus());
    }

    @Test
    void staticResourcePassesWithoutCreatingSession() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/css/circle-ui.css");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertTrue(called.get());
        assertNull(req.getSession(false));
    }

    @Test
    void postWithoutSessionRedirectsToLoginInsteadOfForbiddenPage() throws Exception {
        // Sesión expirada (p. ej. tras redesplegar): el form viejo ya no trae
        // sesión válida; se manda al acceso con sesión fresca, sin error seco.
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/contacts");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertFalse(called.get());
        assertEquals("/", res.getRedirectedUrl());
    }

    @Test
    void postToApiWithWrongTokenReturnsJson403() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/contacts");
        MockHttpSession session = new MockHttpSession();
        CsrfFilter.tokenFor(session);
        req.setSession(session);
        req.addParameter("_csrf", "token-falso");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean called = chainCalled();

        filter.doFilter(req, res, chain(called));

        assertFalse(called.get());
        assertEquals(403, res.getStatus());
        assertTrue(res.getContentAsString().contains("Token CSRF"));
    }
}
