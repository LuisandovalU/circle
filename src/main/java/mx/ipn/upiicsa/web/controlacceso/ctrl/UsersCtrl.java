package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.common.exception.AccessDeniedException;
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

import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class UsersCtrl {
    private static final String MSG_OWN_ONLY = "Solo puedes modificar o eliminar tu propia cuenta.";

    private static void requireOwnAccount(User currentUser, Integer idUsuario) {
        if (currentUser == null || currentUser.getId() == null
                || !currentUser.getId().equals(idUsuario)) {
            throw new AccessDeniedException(MSG_OWN_ONLY);
        }
    }

    private final UserService userService;

    @GetMapping("/users")
    public String index(@CurrentUser User currentUser, Model model) {
        var usersDto = currentUser == null
                ? java.util.List.<UserDto>of()
                : java.util.List.of(UserDto.fromEntity(currentUser));
        model.addAttribute("personas", usersDto);
        model.addAttribute("activePage", "users");
        return "users/index";
    }

    @GetMapping("/users/{id}/edit")
    public String edit(@CurrentUser User currentUser, @PathVariable Integer id,
                       Model model) {
        requireOwnAccount(currentUser, id);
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
        requireOwnAccount(currentUser, id);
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
            session.setAttribute("usuarioSesion", fresh);
            redirectAttributes.addFlashAttribute("message", "Usuario actualizado con éxito.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "No se encontró el usuario.");
        }
        return "redirect:/users";
    }

    @DeleteMapping("/users/{id}")
    public String delete(@CurrentUser User currentUser, @PathVariable Integer id,
                         HttpSession session, RedirectAttributes redirectAttributes) {
        requireOwnAccount(currentUser, id);
        userService.delete(id);
        session.invalidate();
        redirectAttributes.addFlashAttribute("messageConfirmacion", "Tu cuenta fue eliminada.");
        return "redirect:/";
    }
}