package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.ChangePasswordDto;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.UpdateUserDto;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.UserDto;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.controlacceso.service.UserService;
import mx.ipn.upiicsa.web.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de "Mi cuenta": ver, editar y eliminar la cuenta propia.
 *
 * <p>La clave de seguridad está en delegar la comprobación de propiedad al
 * servicio ({@code requireOwnAccount}) en los tres verbos: listar, editar y
 * eliminar operan únicamente sobre el usuario de la sesión (la pantalla
 * muestra solo su cuenta, y al editar se refresca el usuario en sesión para
 * que el nombre que ve el sistema sea el nuevo). Al eliminar, la sesión se
 * invalida por completo.
 * Rúbrica: §4.5 (cada quien solo lo suyo) y §5 (MVC).</p>
 */
@Controller
@RequiredArgsConstructor
public class UsersCtrl {
    private final UserService userService;

    @GetMapping("/users")
    public String index(@CurrentUser User currentUser, Model model) {
        var usersDto = currentUser == null
                ? List.<UserDto>of()
                : List.of(UserDto.fromEntity(currentUser));
        model.addAttribute("personas", usersDto);
        model.addAttribute("activePage", "users");
        return "users/index";
    }

    @GetMapping("/users/{id}/edit")
    public String edit(@CurrentUser User currentUser, @PathVariable Integer id,
                       Model model) {
        userService.requireOwnAccount(currentUser, id);
        User user = userService.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Usuario no encontrado."));
        model.addAttribute("id", user.getId());
        model.addAttribute("userDto", UpdateUserDto.fromEntity(user));
        model.addAttribute("activePage", "users");
        return "users/edit";
    }

    @PutMapping("/users/{id}")
    public String update(@CurrentUser User currentUser, @PathVariable Integer id,
                         @Valid @ModelAttribute("userDto") UpdateUserDto updateUserDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes, HttpSession session) {
        userService.requireOwnAccount(currentUser, id);
        if (!result.hasFieldErrors("username")
                && userService.usernameExistsForOtherUser(updateUserDto.getUsername(), id)) {
            result.rejectValue("username", "duplicate", "Este nombre de usuario ya está en uso.");
        }
        if (result.hasErrors()) {
            model.addAttribute("id", id);
            model.addAttribute("activePage", "users");
            return "users/edit";
        }
        User user = updateUserDto.toEntity();
        user.setId(id);
        Optional<User> updated = userService.update(user);
        if (updated.isPresent()) {
            User fresh = updated.get();
            fresh.setPassword(null);
            // Refrescar el usuario en sesión (§4.5): si cambió el nombre o el
            // username, la cabecera lo muestra al instante sin pedir re-login.
            session.setAttribute("usuarioSesion", fresh);
            redirectAttributes.addFlashAttribute("message", "Usuario actualizado con éxito.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "No se encontró el usuario.");
        }
        return "redirect:/users";
    }

    // Cambiar contraseña (lista oficial del proyecto en la web del curso):
    // solo la propia cuenta y exigiendo la contraseña actual (§4.5).
    @GetMapping("/users/{id}/password")
    public String showChangePassword(@CurrentUser User currentUser, @PathVariable Integer id,
                                     Model model) {
        userService.requireOwnAccount(currentUser, id);
        model.addAttribute("id", id);
        model.addAttribute("changePasswordDto", ChangePasswordDto.builder().build());
        model.addAttribute("activePage", "users");
        return "users/password";
    }

    @PutMapping("/users/{id}/password")
    public String changePassword(@CurrentUser User currentUser, @PathVariable Integer id,
                                 @Valid @ModelAttribute("changePasswordDto") ChangePasswordDto dto,
                                 BindingResult result, Model model,
                                 RedirectAttributes redirectAttributes) {
        userService.requireOwnAccount(currentUser, id);
        if (dto.getNewPassword() != null && !dto.getNewPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch",
                    "La confirmación no coincide con la nueva contraseña.");
        }
        if (result.hasErrors()) {
            model.addAttribute("id", id);
            model.addAttribute("activePage", "users");
            return "users/password";
        }
        try {
            userService.changePassword(id, dto.getCurrentPassword(), dto.getNewPassword());
        } catch (IllegalArgumentException ex) {
            result.rejectValue("currentPassword", "wrongCurrent", ex.getMessage());
            model.addAttribute("id", id);
            model.addAttribute("activePage", "users");
            return "users/password";
        }
        redirectAttributes.addFlashAttribute("message", "Contraseña actualizada con éxito.");
        return "redirect:/users";
    }

    @DeleteMapping("/users/{id}")
    public String delete(@CurrentUser User currentUser, @PathVariable Integer id,
                         HttpSession session, RedirectAttributes redirectAttributes) {
        userService.requireOwnAccount(currentUser, id);
        userService.delete(id);
        session.invalidate();
        redirectAttributes.addFlashAttribute("messageConfirmacion", "Tu cuenta fue eliminada.");
        return "redirect:/";
    }
}