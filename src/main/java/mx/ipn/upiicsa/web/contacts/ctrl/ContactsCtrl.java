package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactDto;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.service.ContactTypesService;
import mx.ipn.upiicsa.web.contacts.service.ContactsService;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactsCtrl {
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String PAGE_CONTACTS = "contacts";
    private static final String REDIRECT_CONTACTS = "redirect:/contacts";

    private final ContactsService contactsService;
    private final ContactTypesService contactTypesService;

    @GetMapping
    public String getAll(@CurrentUser User user, Model model) {
        List<ContactDto> contactDtos = contactsService.getContacts(user.getId()).stream()
                .map(ContactDto::fromEntity).toList();

        Map<String, List<ContactDto>> groupedContacts = new TreeMap<>();
        for (ContactDto dto : contactDtos) {
            groupedContacts.computeIfAbsent(dto.getFirstLetter(), k -> new ArrayList<>()).add(dto);
        }

        model.addAttribute("contacts", contactDtos);
        model.addAttribute("groupedContacts", groupedContacts);
        model.addAttribute("activeLetters", groupedContacts.keySet());
        model.addAttribute("activeTypes", contactTypesService.findActive());
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/index";
    }

    @GetMapping("/map")
    public String showMap(@CurrentUser User user, Model model) {
        List<ContactDto> contactDtos = contactsService.getContacts(user.getId()).stream()
                .map(ContactDto::fromEntity).toList();
        model.addAttribute("contacts", contactDtos);
        model.addAttribute(ATTR_ACTIVE_PAGE, "map");
        return "contacts/map";
    }

    @GetMapping("/new")
    public String showNewForm(Model model) {
        model.addAttribute("contactDto", ContactDto.builder().build());
        model.addAttribute("isEdit", false);
        model.addAttribute(ATTR_ACTIVE_PAGE, "new");
        return "contacts/form";
    }

    @PostMapping
    public String create(@CurrentUser User user,
                         @Valid @ModelAttribute("contactDto") ContactDto contactDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute(ATTR_ACTIVE_PAGE, "new");
            return "contacts/form";
        }
        Contact created = contactsService.create(contactDto.toEntity(), user.getId());
        redirectAttributes.addFlashAttribute("message", "Contacto creado correctamente.");
        return "redirect:/contacts/" + created.getId();
    }

    @GetMapping("/{id}")
    public String detail(@CurrentUser User user, @PathVariable Integer id, Model model) {
        Contact contact = contactsService.requireByIdAndUser(id, user.getId());
        model.addAttribute("contact", ContactDto.fromEntity(contact));
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@CurrentUser User user, @PathVariable Integer id,
                               Model model) {
        Contact contact = contactsService.requireByIdAndUser(id, user.getId());
        model.addAttribute("contactDto", ContactDto.fromEntity(contact));
        model.addAttribute("isEdit", true);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/form";
    }

    @PutMapping("/{id}")
    public String update(@CurrentUser User user, @PathVariable Integer id,
                         @Valid @ModelAttribute("contactDto") ContactDto contactDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            contactDto.setId(id);
            model.addAttribute("isEdit", true);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "contacts/form";
        }
        Contact saved = contactsService.update(id, contactDto.toEntity(), user.getId());
        redirectAttributes.addFlashAttribute("message", "Contacto actualizado correctamente.");
        return "redirect:/contacts/" + saved.getId();
    }

    @DeleteMapping("/{id}")
    public String delete(@CurrentUser User user, @PathVariable Integer id,
                         RedirectAttributes redirectAttributes) {
        boolean deleted = contactsService.delete(id, user.getId());
        if (deleted) {
            redirectAttributes.addFlashAttribute("message", "Contacto eliminado correctamente.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "No se pudo eliminar el contacto.");
        }
        return REDIRECT_CONTACTS;
    }
}