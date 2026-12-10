package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.Contact;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactMethod;
import mx.ipn.upiicsa.web.contacts.bs.implementation.ContactMethodsBs;
import mx.ipn.upiicsa.web.contacts.bs.implementation.ContactTypesBs;
import mx.ipn.upiicsa.web.contacts.bs.implementation.ContactsBs;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactDto;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactMethodDto;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/contacts/{contactRef}/methods")
@RequiredArgsConstructor
public class ContactMethodsCtrl {
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String PAGE_CONTACTS = "contacts";
    private static final String REDIRECT_CONTACTS = "redirect:/contacts";

    private final ContactsBs contactsBs;
    private final ContactTypesBs contactTypesBs;
    private final ContactMethodsBs contactMethodsBs;

    @GetMapping("/new")
    public String showNewForm(@PathVariable("contactRef") String contactRef,
                              HttpSession session,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(contactRef)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        if (contactOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado: el contacto no pertenece a tu cuenta.");
            return REDIRECT_CONTACTS;
        }
        ContactDto contactDto = ContactDto.fromEntity(contactOpt.get());
        model.addAttribute("contact", contactDto);
        model.addAttribute("methodDto", ContactMethodDto.builder().idContact(contactDto.getId()).build());
        model.addAttribute("activeTypes", contactTypesBs.findActive());
        model.addAttribute("isEdit", false);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "methods/form";
    }

    @PostMapping
    public String create(@PathVariable("contactRef") String contactRef,
                         @Valid @ModelAttribute("methodDto") ContactMethodDto methodDto,
                         BindingResult result,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(contactRef)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        if (contactOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado.");
            return REDIRECT_CONTACTS;
        }
        ContactDto contactDto = ContactDto.fromEntity(contactOpt.get());
        if (result.hasErrors()) {
            model.addAttribute("contact", contactDto);
            model.addAttribute("activeTypes", contactTypesBs.findActive());
            model.addAttribute("isEdit", false);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "methods/form";
        }
        var created = contactMethodsBs.create(contactDto.getId(), user.getId(), methodDto.toEntity());
        if (created.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selecciona un tipo de contacto activo válido.");
            return "redirect:/contacts/" + contactDto.getSlug() + "/methods/new";
        }
        redirectAttributes.addFlashAttribute("message", "Medio de contacto agregado correctamente.");
        return "redirect:/contacts/" + contactDto.getSlug();
    }

    @GetMapping("/{methodId}/edit")
    public String showEditForm(@PathVariable("contactRef") String contactRef,
                               @PathVariable("methodId") Integer methodId,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(contactRef)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        Optional<ContactMethod> methodOpt = contactMethodsBs.findByIdAndUser(methodId, user.getId());
        if (contactOpt.isEmpty() || methodOpt.isEmpty()
                || !methodOpt.get().getIdContact().equals(contactOpt.get().getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado: medio de contacto no encontrado.");
            return REDIRECT_CONTACTS;
        }
        model.addAttribute("contact", ContactDto.fromEntity(contactOpt.get()));
        model.addAttribute("methodDto", ContactMethodDto.fromEntity(methodOpt.get()));
        model.addAttribute("activeTypes", contactTypesBs.findActive());
        model.addAttribute("isEdit", true);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "methods/form";
    }

    @PutMapping("/{methodId}")
    public String update(@PathVariable("contactRef") String contactRef,
                         @PathVariable("methodId") Integer methodId,
                         @Valid @ModelAttribute("methodDto") ContactMethodDto methodDto,
                         BindingResult result,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(contactRef)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        if (contactOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado.");
            return REDIRECT_CONTACTS;
        }
        ContactDto contactDto = ContactDto.fromEntity(contactOpt.get());
        if (result.hasErrors()) {
            methodDto.setId(methodId);
            methodDto.setIdContact(contactDto.getId());
            model.addAttribute("contact", contactDto);
            model.addAttribute("activeTypes", contactTypesBs.findActive());
            model.addAttribute("isEdit", true);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "methods/form";
        }
        var updated = contactMethodsBs.update(methodId, user.getId(), methodDto.toEntity());
        if (updated.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No fue posible actualizar el medio de contacto.");
            return "redirect:/contacts/" + contactDto.getSlug();
        }
        redirectAttributes.addFlashAttribute("message", "Medio de contacto actualizado correctamente.");
        return "redirect:/contacts/" + contactDto.getSlug();
    }

    @DeleteMapping("/{methodId}")
    public String delete(@PathVariable("contactRef") String contactRef,
                         @PathVariable("methodId") Integer methodId,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(contactRef)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        boolean deleted = contactMethodsBs.delete(methodId, user.getId());
        if (deleted) {
            redirectAttributes.addFlashAttribute("message", "Medio de contacto eliminado.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado.");
        }
        if (contactOpt.isPresent()) {
            ContactDto dto = ContactDto.fromEntity(contactOpt.get());
            return "redirect:/contacts/" + dto.getSlug();
        }
        return REDIRECT_CONTACTS;
    }
}
