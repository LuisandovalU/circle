package mx.ipn.upiicsa.web.controlacceso.ctrl;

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

    @PostMapping("/")
    public String procesarLogin(@Valid @ModelAttribute("usuarioDto") LoginDto user,
                                BindingResult result, Model model,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "index";
        Optional<User> resultadoUsuario = loginService.login(user.getUsername(), user.getPassword());
        if (resultadoUsuario.isPresent()) {
            User autenticado = resultadoUsuario.get();
            autenticado.setPassword(null);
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

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("messageConfirmacion", "Sesión cerrada correctamente.");
        return "redirect:/";
    }
}