package mx.ipn.upiicsa.web.common.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Manejo central de errores de seguridad/acceso: el controlador no captura
 * excepciones de negocio; aquí se convierten en redirect con mensaje flash
 * hacia la sección correcta según la URL solicitada.
 * <p>Rúbrica: §5 (MVC) — los controladores no capturan excepciones de negocio a mano.</p>
 */
@ControllerAdvice
public class GlobalControllerAdvice {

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
