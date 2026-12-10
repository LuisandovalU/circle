package mx.ipn.upiicsa.web.controlacceso.ctrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import mx.ipn.upiicsa.web.controlacceso.bs.implementation.UserBs;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.UpdateUserDto;
import mx.ipn.upiicsa.web.controlacceso.ctrl.dto.UserDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Slf4j
@Controller
@RequiredArgsConstructor
public class UsersCtrl {
    private final UserBs userBs;

    @GetMapping("/users")
    public String index(Model model) {
        var usersDto = userBs.findAll().stream().map(UserDto::fromEntity).toList();
        model.addAttribute("personas", usersDto);
        model.addAttribute("activePage", "users");
        return "users/index";
    }

    @GetMapping("/users/{id}/edit")
    public String edit(@PathVariable("id") Integer idUsuario, Model model, RedirectAttributes redirectAttributes) {
        Optional<User> resultadoUser = userBs.findById(idUsuario);
        if (resultadoUser.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Usuario no encontrado.");
            return "redirect:/users";
        }
        model.addAttribute("id", resultadoUser.get().getId());
        model.addAttribute("userDto", UpdateUserDto.fromEntity(resultadoUser.get()));
        model.addAttribute("activePage", "users");
        return "users/edit";
    }

    @PutMapping("/users/{id}")
    public String update(@PathVariable("id") Integer idUsuario,
                         @Valid @ModelAttribute("userDto") UpdateUserDto updateUserDto,
                         BindingResult result,
                         Model model,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("username") &&
                userBs.usernameExistsForOtherUser(updateUserDto.getUsername(), idUsuario)) {
            result.rejectValue("username", "duplicate", "Este nombre de usuario ya está en uso.");
        }
        if (result.hasErrors()) {
            model.addAttribute("id", idUsuario);
            model.addAttribute("activePage", "users");
            return "users/edit";
        }
        User user = updateUserDto.toEntity();
        user.setId(idUsuario);
        var updated = userBs.update(user);
        if (updated.isPresent()) {
            var sessionUser = (User) session.getAttribute("usuarioSesion");
            if (sessionUser != null && sessionUser.getId().equals(idUsuario)) {
                User fresh = updated.get();
                fresh.setPassword(null);
                session.setAttribute("usuarioSesion", fresh);
            }
            redirectAttributes.addFlashAttribute("message", "Usuario actualizado con éxito.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "No se encontró el usuario.");
        }
        return "redirect:/users";
    }

    @GetMapping("/users/{id}/destroy")
    public String destroy(@PathVariable("id") Integer idUsuario, Model model, RedirectAttributes redirectAttributes) {
        Optional<User> resultadoUser = userBs.findById(idUsuario);
        if (resultadoUser.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Usuario no encontrado.");
            return "redirect:/users";
        }
        model.addAttribute("id", resultadoUser.get().getId());
        model.addAttribute("userDto", UpdateUserDto.fromEntity(resultadoUser.get()));
        model.addAttribute("activePage", "users");
        return "users/destroy";
    }

    @DeleteMapping("/users/{id}")
    public String delete(@PathVariable("id") Integer idUsuario,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        var sessionUser = (User) session.getAttribute("usuarioSesion");
        userBs.delete(idUsuario);
        if (sessionUser != null && sessionUser.getId().equals(idUsuario)) {
            session.invalidate();
            redirectAttributes.addFlashAttribute("messageConfirmacion", "Tu cuenta fue eliminada.");
            return "redirect:/";
        }
        redirectAttributes.addFlashAttribute("message", "Usuario eliminado con éxito.");
        return "redirect:/users";
    }
}
