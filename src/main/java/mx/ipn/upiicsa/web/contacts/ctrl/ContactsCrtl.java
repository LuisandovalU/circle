package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.Contact;
import mx.ipn.upiicsa.web.contacts.bs.implementation.ContactTypesBs;
import mx.ipn.upiicsa.web.contacts.bs.implementation.ContactsBs;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactDto;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactsCrtl {
    private static final String ATTR_ACTIVE_PAGE = "activePage";
    private static final String PAGE_CONTACTS = "contacts";
    private static final String REDIRECT_CONTACTS = "redirect:/contacts";
    private static final String MSG_DENIED = "Acceso denegado: el contacto no existe o pertenece a otro usuario.";

    private final ContactsBs contactsBs;
    private final ContactTypesBs contactTypesBs;

    @GetMapping
    public String getAll(Model model, HttpSession session) {
        var user = (User) session.getAttribute("usuarioSesion");
        List<ContactDto> contactDtos = contactsBs.getContacts(user.getId())
                .stream()
                .map(ContactDto::fromEntity)
                .toList();

        // Agrupar contactos por letra inicial (A-Z) para el directorio Circle
        Map<String, List<ContactDto>> groupedContacts = new TreeMap<>();
        for (ContactDto dto : contactDtos) {
            String letter = dto.getFirstLetter();
            groupedContacts.computeIfAbsent(letter, k -> new ArrayList<>()).add(dto);
        }

        model.addAttribute("contacts", contactDtos);
        model.addAttribute("groupedContacts", groupedContacts);
        model.addAttribute("activeLetters", groupedContacts.keySet());
        model.addAttribute("activeTypes", contactTypesBs.findActive());
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/index";
    }

    @GetMapping("/map")
    public String showMap(Model model, HttpSession session) {
        var user = (User) session.getAttribute("usuarioSesion");
        List<ContactDto> contactDtos = contactsBs.getContacts(user.getId())
                .stream()
                .map(ContactDto::fromEntity)
                .toList();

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
    public String create(@Valid @ModelAttribute("contactDto") ContactDto contactDto,
                         BindingResult result,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute(ATTR_ACTIVE_PAGE, "new");
            return "contacts/form";
        }
        var user = (User) session.getAttribute("usuarioSesion");
        Contact created = contactsBs.create(contactDto.toEntity(), user.getId());
        redirectAttributes.addFlashAttribute("message", "Contacto creado correctamente.");
        return "redirect:/contacts/" + ContactSlugCodec.toSlug(created.getId(), created.getFullName());
    }

    @GetMapping("/{ref}")
    public String detail(@PathVariable("ref") String ref,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(ref)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        if (contactOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", MSG_DENIED);
            return REDIRECT_CONTACTS;
        }
        ContactDto dto = ContactDto.fromEntity(contactOpt.get());
        if (!dto.getSlug().equals(ref)) {
            return "redirect:/contacts/" + dto.getSlug();
        }
        model.addAttribute("contact", dto);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/detail";
    }

    @GetMapping("/{ref}/edit")
    public String showEditForm(@PathVariable("ref") String ref,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(ref)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        if (contactOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", MSG_DENIED);
            return REDIRECT_CONTACTS;
        }
        ContactDto dto = ContactDto.fromEntity(contactOpt.get());
        if (!dto.getSlug().equals(ref)) {
            return "redirect:/contacts/" + dto.getSlug() + "/edit";
        }
        model.addAttribute("contactDto", dto);
        model.addAttribute("isEdit", true);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/form";
    }

    @PutMapping("/{ref}")
    public String update(@PathVariable("ref") String ref,
                         @Valid @ModelAttribute("contactDto") ContactDto contactDto,
                         BindingResult result,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Optional<Integer> idOpt = ContactSlugCodec.resolveId(ref);
        if (idOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", MSG_DENIED);
            return REDIRECT_CONTACTS;
        }
        Integer idContact = idOpt.get();
        if (result.hasErrors()) {
            contactDto.setId(idContact);
            model.addAttribute("isEdit", true);
            model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
            return "contacts/form";
        }
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> updated = contactsBs.update(idContact, contactDto.toEntity(), user.getId());
        if (updated.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado: no puedes editar este contacto.");
            return REDIRECT_CONTACTS;
        }
        redirectAttributes.addFlashAttribute("message", "Contacto actualizado correctamente.");
        Contact saved = updated.get();
        return "redirect:/contacts/" + ContactSlugCodec.toSlug(saved.getId(), saved.getFullName());
    }

    @GetMapping("/{ref}/destroy")
    public String showDestroyForm(@PathVariable("ref") String ref,
                                  HttpSession session,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        Optional<Contact> contactOpt = ContactSlugCodec.resolveId(ref)
                .flatMap(id -> contactsBs.findByIdAndUser(id, user.getId()));
        if (contactOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", MSG_DENIED);
            return REDIRECT_CONTACTS;
        }
        ContactDto dto = ContactDto.fromEntity(contactOpt.get());
        if (!dto.getSlug().equals(ref)) {
            return "redirect:/contacts/" + dto.getSlug() + "/destroy";
        }
        model.addAttribute("contact", dto);
        model.addAttribute(ATTR_ACTIVE_PAGE, PAGE_CONTACTS);
        return "contacts/destroy";
    }

    @DeleteMapping("/{ref}")
    public String delete(@PathVariable("ref") String ref,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        var user = (User) session.getAttribute("usuarioSesion");
        boolean deleted = ContactSlugCodec.resolveId(ref)
                .map(id -> contactsBs.delete(id, user.getId()))
                .orElse(false);
        if (deleted) {
            redirectAttributes.addFlashAttribute("message", "Contacto eliminado correctamente.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Acceso denegado: no puedes eliminar este contacto.");
        }
        return REDIRECT_CONTACTS;
    }
}
