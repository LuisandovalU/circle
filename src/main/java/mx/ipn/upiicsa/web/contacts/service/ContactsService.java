package mx.ipn.upiicsa.web.contacts.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.model.Contact;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactsService {
    private final ContactJpaRepository repository;

    @Transactional(readOnly = true)
    public List<Contact> getContacts(Integer idUser) {
        return repository.findByIdUserOrderByNameAscLastNameAsc(idUser).stream()
                .map(ContactJpa::toEntity).toList();
    }

    @Transactional(readOnly = true)
    public Contact requireByIdAndUser(Integer idContact, Integer idUser) {
        return repository.findByIdAndIdUser(idContact, idUser)
                .map(ContactJpa::toEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Contacto no encontrado o no pertenece a tu cuenta"));
    }

    @Transactional
    public Contact create(Contact contact, Integer idUser) {
        contact.setId(null);
        contact.setIdUser(idUser);
        contact.setName(contact.getName() != null ? contact.getName().trim() : null);
        contact.setLastName(contact.getLastName() != null ? contact.getLastName().trim() : null);
        contact.setSecondLastName(
                contact.getSecondLastName() != null && !contact.getSecondLastName().isBlank()
                        ? contact.getSecondLastName().trim() : null);
        contact.setNickName(contact.getNickName() != null ? contact.getNickName().trim() : null);
        ContactJpa saved = repository.save(ContactJpa.fromEntity(contact));
        return saved.toEntity();
    }

    @Transactional
    public Contact update(Integer idContact, Contact updated, Integer idUser) {
        Contact existing = requireByIdAndUser(idContact, idUser);
        existing.setName(updated.getName() != null ? updated.getName().trim() : null);
        existing.setLastName(updated.getLastName() != null ? updated.getLastName().trim() : null);
        existing.setSecondLastName(
                updated.getSecondLastName() != null && !updated.getSecondLastName().isBlank()
                        ? updated.getSecondLastName().trim() : null);
        existing.setNickName(updated.getNickName() != null ? updated.getNickName().trim() : null);
        ContactJpa saved = repository.save(ContactJpa.fromEntity(existing));
        return saved.toEntity();
    }

    @Transactional
    public boolean delete(Integer idContact, Integer idUser) {
        if (!repository.existsByIdAndIdUser(idContact, idUser)) return false;
        repository.deleteById(idContact);
        return true;
    }
}