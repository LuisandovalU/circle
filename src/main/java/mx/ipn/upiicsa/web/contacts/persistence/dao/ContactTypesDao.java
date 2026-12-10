package mx.ipn.upiicsa.web.contacts.persistence.dao;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactType;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactTypeJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ContactTypesDao {
    private final ContactTypeJpaRepository contactTypeJpaRepository;

    public List<ContactType> findActive() {
        return contactTypeJpaRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(ContactTypeJpa::toEntity)
                .toList();
    }

    public List<ContactType> findAll() {
        return contactTypeJpaRepository.findAllByOrderByIdAsc()
                .stream()
                .map(ContactTypeJpa::toEntity)
                .toList();
    }

    public Optional<ContactType> findById(Integer idType) {
        return contactTypeJpaRepository.findById(idType).map(ContactTypeJpa::toEntity);
    }
}
