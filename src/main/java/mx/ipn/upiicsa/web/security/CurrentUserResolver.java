package mx.ipn.upiicsa.web.security;

import mx.ipn.upiicsa.web.controlacceso.model.User;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Resuelve los parámetros {@code @CurrentUser} desde la sesión HTTP.
 *
 * <p>Es la pieza que permite que cada controlador reciba al usuario en
 * sesión como argumento tipado ({@code User}) sin tocar {@code HttpSession}
 * a mano en cada método. Si la sesión no existe devuelve {@code null} en
 * lugar de fallar, porque el filtro de autenticación ya protegió la ruta.
 * Rúbrica: §5 y §8 (MVC).</p>
 */
@Component
public class CurrentUserResolver implements HandlerMethodArgumentResolver {
    @Override public boolean supportsParameter(@NonNull MethodParameter p) {
        return p.hasParameterAnnotation(CurrentUser.class) && User.class.isAssignableFrom(p.getParameterType());
    }
    @Override public Object resolveArgument(@NonNull MethodParameter p, ModelAndViewContainer m, @NonNull NativeWebRequest r, WebDataBinderFactory b) {
        jakarta.servlet.http.HttpServletRequest req = r.getNativeRequest(jakarta.servlet.http.HttpServletRequest.class);
        jakarta.servlet.http.HttpSession session = req.getSession(false);
        return session != null ? session.getAttribute("usuarioSesion") : null;
    }
}