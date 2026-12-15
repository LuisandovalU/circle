package mx.ipn.upiicsa.web.common.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.ipn.upiicsa.web.contacts.ctrl.ContactMethodsCtrl;
import mx.ipn.upiicsa.web.contacts.ctrl.ContactsCtrl;
import mx.ipn.upiicsa.web.controlacceso.ctrl.LoginCtrl;
import mx.ipn.upiicsa.web.controlacceso.ctrl.PasswordRecoveryCtrl;
import mx.ipn.upiicsa.web.controlacceso.ctrl.RegisterCtrl;
import mx.ipn.upiicsa.web.controlacceso.ctrl.UsersCtrl;
import mx.ipn.upiicsa.web.security.CsrfFilter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Manejo central de errores de acceso/existencia para las vistas MVC:
 * convierte {@code AccessDeniedException} y {@code EntityNotFoundException} en
 * redirects con mensaje flash hacia la sección correspondiente, mientras la API
 * JSON ({@code /api/contacts}) usa {@code ApiExceptionHandler}. Los errores de
 * validación de formularios ({@code IllegalArgumentException}) se atienden en
 * el propio controlador para conservar lo capturado en pantalla.
 */
@ControllerAdvice(assignableTypes = {
        ContactsCtrl.class,
        ContactMethodsCtrl.class,
        LoginCtrl.class,
        RegisterCtrl.class,
        UsersCtrl.class,
        PasswordRecoveryCtrl.class
})
public class GlobalControllerAdvice {

    /**
     * Expone el token CSRF de la sesión a TODAS las vistas como
     * {@code ${csrfToken}}: cada formulario lo incluye como campo oculto
     * {@code _csrf} y {@code CsrfFilter} lo valida antes del controlador.
     */
    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        return CsrfFilter.tokenFor(session);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, HttpServletRequest request,
                                     RedirectAttributes ra) {
        ra.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:" + homeFor(request);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public String handleNotFound(EntityNotFoundException ex, HttpServletRequest request,
                                  RedirectAttributes ra) {
        ra.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:" + homeFor(request);
    }

    private String homeFor(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return (uri != null && uri.contains("/users")) ? "/users" : "/contacts";
    }
}
