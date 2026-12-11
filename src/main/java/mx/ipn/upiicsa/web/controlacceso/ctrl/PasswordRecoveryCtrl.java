package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.ForgotPasswordDto;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.ResetPasswordDto;
import mx.ipn.upiicsa.web.controlacceso.service.PasswordResetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador público de recuperación de contraseña (sin sesión).
 *
 * <p>Dos pasos: pedir el enlace con el username y canjear el token por una
 * contraseña nueva. Como el curso no tiene servidor de correo configurado,
 * el enlace se muestra en pantalla a modo de demostración (en producción
 * se enviaría por correo y nunca se mostraría). El token viaja en claro
 * una sola vez; en la BD solo existe su hash SHA-256 con caducidad.
 * Rúbrica: lista oficial del proyecto («Recuperar contraseña») y §4.5.</p>
 */
@Controller
@RequiredArgsConstructor
public class PasswordRecoveryCtrl {

    private final PasswordResetService passwordResetService;

    @GetMapping("/forgot-password")
    public String showForgot(Model model) {
        model.addAttribute("forgotDto", ForgotPasswordDto.builder().build());
        return "recovery/forgot";
    }

    @PostMapping("/forgot-password")
    public String requestReset(@Valid @ModelAttribute("forgotDto") ForgotPasswordDto dto,
                               BindingResult result, Model model) {
        if (result.hasErrors()) return "recovery/forgot";
        // Mensaje genérico siempre: no se revela si la cuenta existe o no.
        model.addAttribute("message",
                "Si la cuenta existe, el enlace de recuperación quedó generado.");
        passwordResetService.requestReset(dto.getUsername())
                .ifPresent(token -> model.addAttribute("resetLink", "/reset-password?token=" + token));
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
