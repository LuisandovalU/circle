package mx.ipn.upiicsa.web.contacts.ctrl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactDto;
import mx.ipn.upiicsa.web.contacts.ctrl.dto.ContactMethodDto;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.service.ContactMethodsService;
import mx.ipn.upiicsa.web.contacts.service.ContactsService;
import mx.ipn.upiicsa.web.controlacceso.model.User;
import mx.ipn.upiicsa.web.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST en JSON de contactos y medios ({@code /api/contacts}).
 *
 * <p>Es la misma funcionalidad de las pantallas Thymeleaf, expuesta como
 * API: la lista oficial del proyecto pide completar el API REST y esta es
 * su superficie. No duplica reglas: delega en los mismos servicios, así que
 * el aislamiento por dueño (§4.5), la validación por tipo y los duplicados
 * se aplican igual que en la web. Requiere sesión autenticada (filtro) y,
 * para mutaciones, el token CSRF en el header {@code X-CSRF-TOKEN} o campo
 * {@code _csrf} (los mismos del navegador).
 * Rúbrica: §4.1/§4.2 (CRUD), §4.5 y §8 MVC/REST.</p>
 */
@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactsApiCtrl {

    private final ContactsService contactsService;
    private final ContactMethodsService contactMethodsService;

    @GetMapping
    public List<Contact> list(@CurrentUser User user) {
        return contactsService.getContacts(user.getId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contact create(@CurrentUser User user, @Valid @RequestBody ContactDto dto) {
        return contactsService.create(dto.toEntity(), user.getId());
    }

    @GetMapping("/{id}")
    public Contact detail(@CurrentUser User user, @PathVariable Integer id) {
        return contactsService.requireByIdAndUser(id, user.getId());
    }

    @PutMapping("/{id}")
    public Contact update(@CurrentUser User user, @PathVariable Integer id,
                          @Valid @RequestBody ContactDto dto) {
        return contactsService.update(id, dto.toEntity(), user.getId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@CurrentUser User user, @PathVariable Integer id) {
        return contactsService.delete(id, user.getId())
                ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/methods")
    public List<ContactMethod> listMethods(@CurrentUser User user, @PathVariable Integer id) {
        contactsService.requireByIdAndUser(id, user.getId());
        return contactMethodsService.findByContact(id);
    }

    @PostMapping("/{id}/methods")
    @ResponseStatus(HttpStatus.CREATED)
    public ContactMethod createMethod(@CurrentUser User user, @PathVariable Integer id,
                                      @Valid @RequestBody ContactMethodDto dto) {
        contactsService.requireByIdAndUser(id, user.getId());
        return contactMethodsService.create(id, user.getId(), dto.toEntity());
    }

    @GetMapping("/{id}/methods/{methodId}")
    public ContactMethod methodDetail(@CurrentUser User user, @PathVariable Integer id,
                                      @PathVariable Integer methodId) {
        return contactMethodsService.requireMethodInContact(methodId, id, user.getId());
    }

    @PutMapping("/{id}/methods/{methodId}")
    public ContactMethod updateMethod(@CurrentUser User user, @PathVariable Integer id,
                                      @PathVariable Integer methodId,
                                      @Valid @RequestBody ContactMethodDto dto) {
        return contactMethodsService.update(methodId, user.getId(), dto.toEntity());
    }

    @DeleteMapping("/{id}/methods/{methodId}")
    public ResponseEntity<Void> deleteMethod(@CurrentUser User user, @PathVariable Integer id,
                                             @PathVariable Integer methodId) {
        return contactMethodsService.delete(methodId, id, user.getId())
                ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
