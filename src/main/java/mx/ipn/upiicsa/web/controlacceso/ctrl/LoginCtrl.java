package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.LoginDto;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.service.LoginService;
import mx.ipn.upiicsa.web.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controlador de acceso: pantalla inicial y procesamiento del login.
 *
 * <p>Si ya hay sesión, redirige a los contactos. Al autenticar guarda en la
 * sesión al usuario **sin la contraseña** (el hash nunca viaja a la vista ni
 * queda en memoria de la sesión) y muestra el aviso de bienvenida con flash.
 * Si las credenciales fallan, regresa a la misma pantalla de acceso con el
 * mensaje en español, sin revelar si falló el usuario o la contraseña.
 * Rúbrica: §4.5 (solo usuarios autenticados) y §5 (validación de campos).</p>
 */
@Controller
@RequiredArgsConstructor
public class LoginCtrl {
    private final LoginService loginService;

    @GetMapping("/")
    public String inicio(@CurrentUser User usuarioSesion, Model model) {
        if (usuarioSesion != null) return "redirect:/contacts";
        model.addAttribute("usuarioDto", LoginDto.builder().build());
        return "index";
    }

    /**
     * Autentica y abre la sesión. El usuario se guarda con la contraseña en
     * {@code null} a propósito: el hash BCrypt nunca debe quedar en la sesión
     * ni llegar a las vistas (§4.5). Si no coincide, el mismo error genérico
     * cubre usuario inexistente y contraseña mala (no se filtra cuál fue).
     */
    @PostMapping("/")
    public String procesarLogin(@Valid @ModelAttribute("usuarioDto") LoginDto user,
                                 BindingResult result, Model model,
                                 HttpSession session, HttpServletRequest request,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "index";
        Optional<User> resultadoUsuario = loginService.login(user.getUsername(), user.getPassword());
        if (resultadoUsuario.isPresent()) {
            User autenticado = resultadoUsuario.get();
            autenticado.setPassword(null);
            // Rotación del id de sesión al autenticar (anti session-fixation):
            // changeSessionId emite id y cookie nuevos conservando la sesión;
            // invalidate()+getSession(true) dejaba al navegador con el id viejo
            // en la URL del redirect y el filtro lo rebotaba al acceso. El token
            // CSRF también se regenera (se quita el de la sesión anónima).
            request.changeSessionId();
            session.removeAttribute(mx.ipn.upiicsa.web.security.CsrfFilter.SESSION_ATTR);
            session.setAttribute("usuarioSesion", autenticado);
            redirectAttributes.addFlashAttribute("message", "Bienvenido, " + autenticado.getFullName() + ".");
            return "redirect:/contacts";
        }
        model.addAttribute("errorMessage", "Usuario o contraseña incorrectos.");
        return "index";
    }

    @GetMapping("/welcome")
    public String welcome() {
        return "redirect:/contacts";
    }

    // Solo POST: cerrar sesión es una acción que muta estado y un GET sería
    // disparable por cualquier imagen/enlace de un sitio tercero (CSRF de
    // logout). La navegación lo hace con formularios POST + token _csrf.
    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("messageConfirmacion", "Sesión cerrada correctamente.");
        return "redirect:/";
    }
}