package mx.ipn.upiicsa.web.contacts.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactMethodJpaRepository;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactTypeJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactMethodsService {
    private final ContactMethodJpaRepository methodRepository;
    private final ContactTypeJpaRepository typeRepository;

    @Transactional(readOnly = true)
    public List<ContactMethod> findByContact(Integer idContact) {
        return methodRepository.findByIdContactOrderByIdAsc(idContact).stream()
                .map(ContactMethodJpa::toEntity).toList();
    }

    @Transactional(readOnly = true)
    public ContactMethod requireByIdAndUser(Integer idMethod, Integer idUser) {
        return methodRepository.findByIdAndContactIdUser(idMethod, idUser)
                .map(ContactMethodJpa::toEntity)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Medio de contacto no encontrado o no pertenece a tu cuenta"));
    }

    public ContactMethod requireMethodInContact(Integer idMethod, Integer idContact, Integer idUser) {
        ContactMethod method = requireByIdAndUser(idMethod, idUser);
        if (!method.getIdContact().equals(idContact)) {
            throw new EntityNotFoundException("El medio no pertenece al contacto indicado");
        }
        return method;
    }

    @Transactional
    public ContactMethod create(Integer idContact, Integer idUser, ContactMethod method) {
        mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa type =
                typeRepository.findById(method.getIdType())
                        .orElseThrow(() -> new EntityNotFoundException("Tipo de contacto no encontrado"));
        if (!Boolean.TRUE.equals(type.getActive())) {
            throw new IllegalArgumentException("Selecciona un tipo de contacto activo válido");
        }
        method.setId(null);
        method.setIdContact(idContact);
        method.setValue(method.getValue() != null ? method.getValue().trim() : null);
        ContactMethodJpa saved = methodRepository.save(ContactMethodJpa.fromEntity(method));
        return saved.toEntity();
    }

    @Transactional
    public ContactMethod update(Integer idMethod, Integer idUser, ContactMethod updated) {
        ContactMethod existing = requireByIdAndUser(idMethod, idUser);
        mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa type =
                typeRepository.findById(updated.getIdType())
                        .orElseThrow(() -> new EntityNotFoundException("Tipo de contacto no encontrado"));
        if (!Boolean.TRUE.equals(type.getActive())) {
            throw new IllegalArgumentException("Selecciona un tipo de contacto activo válido");
        }
        existing.setIdType(updated.getIdType());
        existing.setValue(updated.getValue() != null ? updated.getValue().trim() : null);
        ContactMethodJpa saved = methodRepository.save(ContactMethodJpa.fromEntity(existing));
        return saved.toEntity();
    }

    @Transactional
    public boolean delete(Integer idMethod, Integer idUser) {
        if (!methodRepository.existsByIdAndContactIdUser(idMethod, idUser)) return false;
        methodRepository.deleteById(idMethod);
        return true;
    }
}