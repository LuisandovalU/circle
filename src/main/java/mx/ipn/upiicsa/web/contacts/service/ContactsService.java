package mx.ipn.upiicsa.web.contacts.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reglas de negocio de contactos.
 *
 * <p>La actualización modifica la entidad administrada por JPA dentro de la
 * transacción (dirty checking): así nunca se reemplaza la colección de medios
 * por una vacía, error que con {@code orphanRemoval} borraría los medios.</p>
 * <p>Rúbrica: §4.1 (CRUD de contactos propios), §4.5 (aislamiento) y §5 (servicio transaccional).</p>
 */
@Service
@RequiredArgsConstructor
public class ContactsService {
    private final ContactJpaRepository repository;

    @Transactional(readOnly = true)
    public List<Contact> getContacts(Integer idUser) {
        return repository.findWithMethodsByUserId(idUser).stream()
                .map(ContactJpa::toEntity).toList();
    }

    @Transactional(readOnly = true)
    public Contact requireByIdAndUser(Integer idContact, Integer idUser) {
        return findManagedWithMethods(idContact, idUser).toEntity();
    }

    @Transactional
    public Contact create(Contact contact, Integer idUser) {
        contact.setId(null);
        contact.setIdUser(idUser);
        normalize(contact);
        ContactJpa saved = repository.save(ContactJpa.fromEntity(contact));
        return saved.toEntity();
    }

    @Transactional
    public Contact update(Integer idContact, Contact updated, Integer idUser) {
        ContactJpa managed = findManagedWithMethods(idContact, idUser);
        managed.setName(trimOrNull(updated.getName()));
        managed.setLastName(trimOrNull(updated.getLastName()));
        managed.setSecondLastName(
                updated.getSecondLastName() != null && !updated.getSecondLastName().isBlank()
                        ? updated.getSecondLastName().trim() : null);
        managed.setNickName(trimOrNull(updated.getNickName()));
        return repository.save(managed).toEntity();
    }

    @Transactional
    public boolean delete(Integer idContact, Integer idUser) {
        if (!repository.existsByIdAndUserId(idContact, idUser)) return false;
        repository.deleteById(idContact);
        return true;
    }

    /** Busca el contacto solo si pertenece al usuario; si no, no existe para él. */
    private ContactJpa findManagedWithMethods(Integer idContact, Integer idUser) {
        return repository.findWithMethodsByIdAndUserId(idContact, idUser)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Contacto no encontrado o no pertenece a tu cuenta"));
    }

    private void normalize(Contact contact) {
        contact.setName(trimOrNull(contact.getName()));
        contact.setLastName(trimOrNull(contact.getLastName()));
        contact.setSecondLastName(
                contact.getSecondLastName() != null && !contact.getSecondLastName().isBlank()
                        ? contact.getSecondLastName().trim() : null);
        contact.setNickName(trimOrNull(contact.getNickName()));
    }

    private String trimOrNull(String value) {
        return value != null ? value.trim() : null;
    }
}
