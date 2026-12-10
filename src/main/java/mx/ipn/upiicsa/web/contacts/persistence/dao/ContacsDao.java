package mx.ipn.upiicsa.web.contacts.persistence.dao;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.Contact;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ContacsDao {
    private final ContactJpaRepository contactJpaRepository;

    public List<Contact> findAllByUser(Integer idUser) {
        return contactJpaRepository.findByIdUserOrderByNameAscLastNameAsc(idUser)
                .stream()
                .map(ContactJpa::toEntity)
                .toList();
    }

    public Optional<Contact> findByIdAndUser(Integer idContact, Integer idUser) {
        return contactJpaRepository.findByIdAndIdUser(idContact, idUser)
                .map(ContactJpa::toEntity);
    }

    public Contact save(Contact contact) {
        ContactJpa saved = contactJpaRepository.save(ContactJpa.fromEntity(contact));
        return saved.toEntity();
    }

    public void deleteById(Integer idContact) {
        contactJpaRepository.deleteById(idContact);
    }
}
