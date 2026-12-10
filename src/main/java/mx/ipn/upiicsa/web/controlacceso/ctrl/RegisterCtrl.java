package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.ipn.upiicsa.web.controlacceso.bs.implementation.UserBs;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.RegisterUserDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequiredArgsConstructor
public class RegisterCtrl {
    private final UserBs userBs;

    @GetMapping("/register/new")
    public String editNew(Model model) {
        model.addAttribute("registerUserDto", RegisterUserDto.builder().build());
        return "register/new";
    }

    @PostMapping("/register")
    public String create(@Valid @ModelAttribute("registerUserDto") RegisterUserDto registerUserDto,
                         BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("username") && userBs.usernameExists(registerUserDto.getUsername())) {
            result.rejectValue("username", "duplicate", "Este nombre de usuario ya está registrado.");
        }
        if (result.hasErrors()) {
            return "register/new";
        }
        userBs.create(registerUserDto.toEntity());
        redirectAttributes.addFlashAttribute("messageConfirmacion", "Usuario registrado con éxito. Ahora puedes iniciar sesión.");
        return "redirect:/";
    }
}
