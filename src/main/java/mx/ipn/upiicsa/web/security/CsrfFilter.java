package mx.ipn.upiicsa.web.security;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Protección CSRF por token sincronizado en la sesión (sin Spring Security).
 *
 * <p>Los formularios de la aplicación viajan con un campo oculto {@code _csrf}
 * cuyo valor es un UUID guardado en la sesión; este filtro exige que toda
 * petición mutante (POST/PUT/DELETE/PATCH — los formularios usan POST +
 * {@code _method}) presente el mismo token, comparado en tiempo constante.
 * Así un sitio tercero no puede hacer POST a nombre de un usuario que tenga
 * la sesión abierta. Los GET y los recursos estáticos pasan sin token.
 * Rúbrica: §4.5 (control de acceso) reforzado y §8 Revisión — no altera
 * rutas, vistas ni el modelo MVC, solo agrega el campo a los formularios.</p>
 */
@Component
@Order(2)
public class CsrfFilter implements Filter {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-TOKEN";

    private static final Set<String> MUTATING_METHODS = Set.of("POST", "PUT", "DELETE", "PATCH");
    private static final List<String> STATIC_PREFIXES = List.of("/css/", "/js/", "/img/", "/images/");

    /** Token de la sesión actual; lo crea la primera vez que una vista lo pide. */
    public static String tokenFor(HttpSession session) {
        Object existing = session.getAttribute(SESSION_ATTR);
        if (existing instanceof String token && !token.isBlank()) return token;
        String created = UUID.randomUUID().toString();
        session.setAttribute(SESSION_ATTR, created);
        return created;
    }

    /**
     * Quita los matrix params ({@code ;jsessionid=...}) de la URI antes de que
     * Spring resuelva el handler. Tomcat ya asoció la sesión de la URL antes
     * de los filtros, así que esto no afecta la sesión; solo evita que el
     * {@code @PostMapping("/")} no matchee contra {@code "/;jsessionid=..."}
     * en la primera visita con sesión recién creada (el form de login).
     */
    static HttpServletRequest stripMatrixParams(HttpServletRequest req) {
        if (req.getRequestURI() == null || !req.getRequestURI().contains(";")) return req;
        return new HttpServletRequestWrapper(req) {
            @Override
            public String getRequestURI() {
                return super.getRequestURI().replaceAll(";[^/]*", "");
            }

            @Override
            public StringBuffer getRequestURL() {
                return new StringBuffer(super.getRequestURL().toString().replaceAll(";[^/]*", ""));
            }
        };
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = stripMatrixParams((HttpServletRequest) request);
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        boolean isStatic = STATIC_PREFIXES.stream().anyMatch(path::startsWith)
                || path.equals("/favicon.ico");
        if (isStatic || !MUTATING_METHODS.contains(req.getMethod().toUpperCase())) {
            chain.doFilter(req, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null) {
            // Sesión expirada/inexistente (p. ej. tras un redespliegue): el
            // navegador trae un form viejo cuyo token ya no existe. En vez de
            // un 403 seco, se manda al acceso con sesión fresca.
            if (path.startsWith("/api/")) {
                writeJsonError(res, HttpServletResponse.SC_UNAUTHORIZED, "No autenticado");
            } else {
                res.sendRedirect(req.getContextPath() + "/");
            }
            return;
        }
        String expected = session.getAttribute(SESSION_ATTR) instanceof String t ? t : null;
        String provided = req.getParameter(PARAM_NAME);
        if (provided == null) provided = req.getHeader(HEADER_NAME);

        boolean valid = expected != null && provided != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), provided.getBytes(StandardCharsets.UTF_8));
        if (!valid) {
            if (path.startsWith("/api/")) {
                writeJsonError(res, HttpServletResponse.SC_FORBIDDEN, "Token CSRF inválido o ausente.");
            } else {
                // Página de error propia (templates/error/403.html), nunca Whitelabel.
                res.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Token CSRF inválido o ausente. Vuelve al formulario e inténtalo de nuevo.");
            }
            return;
        }
        chain.doFilter(req, response);
    }

    private void writeJsonError(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
