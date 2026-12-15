package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.ForgotPasswordDto;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.ResetPasswordDto;
import mx.ipn.upiicsa.web.controlacceso.service.PasswordResetService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador público de recuperación de contraseña (sin sesión).
 *
 * <p>Dos pasos: pedir el enlace con el username y canjear el token por una
 * contraseña nueva. Como el proyecto escolar no cuenta con servidor SMTP,
 * {@code app.recovery.demo-link} permite mostrar el enlace en pantalla para
 * demostrar el flujo en clase (desactivable con {@code APP_RECOVERY_DEMO_LINK=false}).
 * En BD solo se almacena el hash SHA-256 del token con caducidad de 30 minutos.</p>
 */
@Controller
@RequiredArgsConstructor
public class PasswordRecoveryCtrl {

    private final PasswordResetService passwordResetService;

    @Value("${app.recovery.demo-link:true}")
    private boolean showDemoLink = true;

    @GetMapping("/forgot-password")
    public String showForgot(Model model) {
        model.addAttribute("forgotDto", ForgotPasswordDto.builder().build());
        return "recovery/forgot";
    }

    @PostMapping("/forgot-password")
    public String requestReset(@Valid @ModelAttribute("forgotDto") ForgotPasswordDto dto,
                               BindingResult result, Model model) {
        if (result.hasErrors()) return "recovery/forgot";
        model.addAttribute("message",
                "Si la cuenta existe, el enlace de recuperación quedó generado.");
        passwordResetService.requestReset(dto.getUsername()).ifPresent(token -> {
            // En modo demostración escolar se expone el enlace porque no hay servidor de correo.
            if (showDemoLink) {
                model.addAttribute("resetLink", "/reset-password?token=" + token);
            }
        });
        model.addAttribute("forgotDto", dto);
        return "recovery/forgot";
    }

    @GetMapping("/reset-password")
    public String showReset(@RequestParam(value = "token", required = false) String token, Model model) {
        model.addAttribute("resetDto", ResetPasswordDto.builder().token(token).build());
        if (token == null || token.isBlank()) {
            model.addAttribute("errorMessage",
                    "El enlace de recuperación no es válido. Solicita uno nuevo.");
        }
        return "recovery/reset";
    }

    @PostMapping("/reset-password")
    public String reset(@Valid @ModelAttribute("resetDto") ResetPasswordDto dto,
                        BindingResult result, Model model,
                        RedirectAttributes redirectAttributes) {
        if (dto.getNewPassword() != null && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch",
                    "La confirmación no coincide con la nueva contraseña.");
        }
        if (result.hasErrors()) return "recovery/reset";
        try {
            passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
        } catch (IllegalArgumentException ex) {
            result.rejectValue("token", "invalid", ex.getMessage());
            model.addAttribute("resetDto", dto);
            return "recovery/reset";
        }
        redirectAttributes.addFlashAttribute("messageConfirmacion",
                "Contraseña actualizada. Inicia sesión con la nueva.");
        return "redirect:/";
    }
}
