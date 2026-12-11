package mx.ipn.upiicsa.web.contacts.service;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.model.ContactType;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactTypeJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactTypesService {
    private final ContactTypeJpaRepository repository;

    public List<ContactType> findActive() {
        return repository.findByActiveTrueOrderByIdAsc().stream()
                .map(mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa::toEntity).toList();
    }

    public List<ContactType> findAll() {
        return repository.findAllByOrderByIdAsc().stream()
                .map(mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa::toEntity).toList();
    }

    public Optional<ContactType> findById(Integer idType) {
        return repository.findById(idType)
                .map(mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa::toEntity);
    }
}