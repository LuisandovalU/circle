package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactDto;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactMethodDto;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.service.ContactMethodsService;
import mx.ipn.upiicsa.web.contacts.service.ContactTypesService;
import mx.ipn.upiicsa.web.contacts.service.ContactsService;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador REST de los medios de contacto: {@code /contacts/{id}/methods}.
 *
 * <p>Expone alta, edición y borrado de medios. El controlador solo recibe el
 * formulario, delega la validación y la propiedad en el servicio y responde
 * con la vista o un redirect con mensaje flash; si el valor no cumple el
 * formato del tipo, permanece en el formulario mostrando el error.
 * Rúbrica: §4.2 (gestión de medios), §5 (MVC + binding + validación) y
 * §8 MVC/REST.</p>
 */
@Controller
@RequestMapping("/contacts/{contactId}/methods")
@RequiredArgsConstructor
public class ContactMethodsCtrl {
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String PAGE_CONTACTS = "contacts";
    private final ContactsService contactsService;
    private final ContactTypesService contactTypesService;
    private final ContactMethodsService contactMethodsService;

    @GetMapping("/new")
    public String showNewForm(@CurrentUser User user, @PathVariable Integer contactId, Model model) {
        Contact contact = contactsService.requireByIdAndUser(contactId, user.getId());
        model.addAttribute("contact", ContactDto.fromEntity(contact));
        model.addAttribute("methodDto", ContactMethodDto.builder().idContact(contactId).build());
        model.addAttribute("activeTypes", contactTypesService.findActive());
        model.addAttribute("isEdit", false);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "methods/form";
    }

    @PostMapping
    public String create(@CurrentUser User user, @PathVariable Integer contactId,
                         @Valid @ModelAttribute("methodDto") ContactMethodDto methodDto,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        Contact contact = contactsService.requireByIdAndUser(contactId, user.getId());
        if (result.hasErrors()) {
            model.addAttribute("contact", ContactDto.fromEntity(contact));
            model.addAttribute("activeTypes", contactTypesService.findActive());
            model.addAttribute("isEdit", false);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "methods/form";
        }
        try {
            contactMethodsService.create(contactId, user.getId(), methodDto.toEntity());
        } catch (IllegalArgumentException ex) {
            // Permanece en el formulario con el mensaje visible y lo capturado intacto.
            model.addAttribute("contact", ContactDto.fromEntity(contact));
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeTypes", contactTypesService.findActive());
            model.addAttribute("isEdit", false);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "methods/form";
        }
        redirectAttributes.addFlashAttribute("message", "Medio de contacto agregado correctamente.");
        return "redirect:/contacts/" + contactId;
    }

    // Consulta de UN medio (lista oficial del proyecto): recurso propio con
    // GET, verificando que el medio pertenezca al contacto de la URL y que
    // ese contacto sea del usuario en sesión (§4.2 + §4.5).
    @GetMapping("/{methodId}")
    public String detail(@CurrentUser User user, @PathVariable Integer contactId,
                         @PathVariable Integer methodId, Model model) {
        Contact contact = contactsService.requireByIdAndUser(contactId, user.getId());
        ContactMethod method = contactMethodsService.requireMethodInContact(methodId, contactId, user.getId());
        model.addAttribute("contact", ContactDto.fromEntity(contact));
        model.addAttribute("method", method);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "methods/detail";
    }

    @GetMapping("/{methodId}/edit")
    public String showEditForm(@CurrentUser User user, @PathVariable Integer contactId,
                               @PathVariable Integer methodId, Model model) {
        Contact contact = contactsService.requireByIdAndUser(contactId, user.getId());
        ContactMethod method = contactMethodsService.requireMethodInContact(methodId, contactId, user.getId());
        model.addAttribute("contact", ContactDto.fromEntity(contact));
        model.addAttribute("methodDto", ContactMethodDto.fromEntity(method));
        model.addAttribute("activeTypes", contactTypesService.findActive());
        model.addAttribute("isEdit", true);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "methods/form";
    }

    @PutMapping("/{methodId}")
    public String update(@CurrentUser User user, @PathVariable Integer contactId,
                         @PathVariable Integer methodId,
                         @Valid @ModelAttribute("methodDto") ContactMethodDto methodDto,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        Contact contact = contactsService.requireByIdAndUser(contactId, user.getId());
        if (result.hasErrors()) {
            methodDto.setId(methodId);
            methodDto.setIdContact(contactId);
            model.addAttribute("contact", ContactDto.fromEntity(contact));
            model.addAttribute("activeTypes", contactTypesService.findActive());
            model.addAttribute("isEdit", true);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "methods/form";
        }
        try {
            contactMethodsService.update(methodId, contactId, user.getId(), methodDto.toEntity());
        } catch (IllegalArgumentException ex) {
            // Permanece en el formulario de edición con el mensaje visible.
            methodDto.setId(methodId);
            methodDto.setIdContact(contactId);
            model.addAttribute("contact", ContactDto.fromEntity(contact));
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeTypes", contactTypesService.findActive());
            model.addAttribute("isEdit", true);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "methods/form";
        }
        redirectAttributes.addFlashAttribute("message", "Medio de contacto actualizado correctamente.");
        return "redirect:/contacts/" + contactId;
    }

    @DeleteMapping("/{methodId}")
    public String delete(@CurrentUser User user, @PathVariable Integer contactId,
                         @PathVariable Integer methodId, RedirectAttributes redirectAttributes) {
        boolean deleted = contactMethodsService.delete(methodId, contactId, user.getId());
        redirectAttributes.addFlashAttribute(deleted ? "message" : "errorMessage",
                deleted ? "Medio de contacto eliminado." : "No se pudo eliminar el medio.");
        return "redirect:/contacts/" + contactId;
    }
}