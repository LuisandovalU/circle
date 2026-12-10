package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.bs.implementation.LoginBs;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.LoginDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Slf4j
@Controller
@RequiredArgsConstructor
public class LoginCtrl {
    private final LoginBs loginBs;

    @GetMapping("/")
    public String inicio(Model model, HttpSession session) {
        var usuarioSesion = (User) session.getAttribute("usuarioSesion");
        if (usuarioSesion != null) {
            return "redirect:/contacts";
        }
        model.addAttribute("usuarioDto", LoginDto.builder().build());
        return "index";
    }

    @PostMapping("/")
    public String procesarLogin(@Valid @ModelAttribute("usuarioDto") LoginDto user,
                                BindingResult result,
                                Model model,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "index";
        }
        Optional<User> resultadoUsuario = loginBs.login(user.getUsername(), user.getPassword());
        if (resultadoUsuario.isPresent()) {
            User autenticado = resultadoUsuario.get();
            autenticado.setPassword(null);
            session.setAttribute("usuarioSesion", autenticado);
            redirectAttributes.addFlashAttribute("message", "Bienvenido, " + autenticado.getFullName() + ".");
            return "redirect:/contacts";
        } else {
            model.addAttribute("errorMessage", "Usuario o contraseña incorrectos.");
            return "index";
        }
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
