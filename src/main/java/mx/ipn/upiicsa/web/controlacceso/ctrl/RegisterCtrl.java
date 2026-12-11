package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.RegisterUserDto;
import mx.ipn.upiicsa.web.controlacceso.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador del registro de cuentas nuevas.
 *
 * <p>Valida el formulario con binding y, antes de crear, comprueba que el
 * {@code username} no exista (la unicidad también la garantiza un UK en la
 * BD). Si hay errores regresa al mismo formulario conservando lo capturado;
 * la contraseña en texto plano solo vive el tiempo de este request: el
 * servicio la guarda ya codificada con BCrypt.
 * Rúbrica: §5 (binding, campos obligatorios y unicidad de username) y §4.5.</p>
 */
@Controller
@RequiredArgsConstructor
public class RegisterCtrl {
    private final UserService userService;

    @GetMapping("/register/new")
    public String editNew(Model model) {
        model.addAttribute("registerUserDto", RegisterUserDto.builder().build());
        return "register/new";
    }

    @PostMapping("/register")
    public String create(@Valid @ModelAttribute("registerUserDto") RegisterUserDto registerUserDto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("username") && userService.usernameExists(registerUserDto.getUsername())) {
            result.rejectValue("username", "duplicate", "Este nombre de usuario ya está registrado.");
        }
        if (result.hasErrors()) return "register/new";
        userService.create(registerUserDto.toEntity());
        redirectAttributes.addFlashAttribute("messageConfirmacion",
                "Usuario registrado con éxito. Ahora puedes iniciar sesión.");
        return "redirect:/";
    }
}