package mx.ipn.upiicsa.web.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * Filtro de seguridad que protege todas las rutas privadas (§4.5).
 *
 * <p>Deja pasar solo las rutas públicas (login, registro, logout) y los
 * recursos estáticos; cualquier otra URL exige {@code usuarioSesion} en la
 * sesión o redirige al acceso. En respuestas autenticadas pone cabeceras
 * {@code no-cache} para que el botón "atrás" del navegador no muestre
 * páginas privadas después de cerrar sesión.
 * Rúbrica: §4.5 (solo autenticados) y §5 (Spring Boot).</p>
 */
@Slf4j
@Component
@Order(1)
public class AuthenticationFilter extends HttpFilter {

    private final List<String> rutasPublicas = List.of(
            "/",
            "/register",
            "/register/new",
            "/forgot-password",
            "/reset-password",
            "/logout"
    );

    private final List<String> recursosEstaticos = List.of(
            "/css/", "/js/", "/img/", "/images/", "/favicon.ico", "/error"
    );

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());
        // Tomcat reescribe URLs con ";jsessionid=..." cuando la sesión aún no
        // tiene cookie confirmada (p. ej. la acción del form de login en la
        // primera visita): ese sufijo NO es parte de la ruta. Sin quitarlo,
        // "/;jsessionid=..." no coincide con "/" y el filtro rebotaba el
        // propio POST de login en navegadores (curl no lo reproducía).
        int matrix = path.indexOf(';');
        if (matrix >= 0) path = path.substring(0, matrix);

        boolean esPublico = rutasPublicas.contains(path) ||
                recursosEstaticos.stream().anyMatch(path::startsWith);

        if (esPublico) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuarioSesion") != null) {
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
            chain.doFilter(request, response);
        } else {
            log.info("Acceso denegado sin sesión a: {}", path);
            if (path.startsWith("/api/")) {
                // La API responde JSON, no un redirect HTML a la pantalla de acceso.
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"No autenticado\"}");
            } else {
                response.sendRedirect(contextPath + "/");
            }
        }
    }
}
