package mx.ipn.upiicsa.web.contacts.persistence.dao;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactMethod;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactMethodJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ContactMethodsDao {
    private final ContactMethodJpaRepository contactMethodJpaRepository;

    public List<ContactMethod> findByContact(Integer idContact) {
        return contactMethodJpaRepository.findByIdContactOrderByIdAsc(idContact)
                .stream()
                .map(ContactMethodJpa::toEntity)
                .toList();
    }

    public Optional<ContactMethod> findByIdAndUser(Integer idMethod, Integer idUser) {
        return contactMethodJpaRepository.findByIdAndContactIdUser(idMethod, idUser)
                .map(ContactMethodJpa::toEntity);
    }

    public ContactMethod save(ContactMethod method) {
        ContactMethodJpa saved = contactMethodJpaRepository.save(ContactMethodJpa.fromEntity(method));
        return saved.toEntity();
    }

    public void deleteById(Integer idMethod) {
        contactMethodJpaRepository.deleteById(idMethod);
    }
}
