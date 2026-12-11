package mx.ipn.upiicsa.web.security;

import mx.ipn.upiicsa.web.controlacceso.model.User;
import org.springframework.core.MethodParameter;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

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