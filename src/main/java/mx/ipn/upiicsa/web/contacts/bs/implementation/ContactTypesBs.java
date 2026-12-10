package mx.ipn.upiicsa.web.contacts.bs.implementation;

import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactType;
import mx.ipn.upiicsa.web.contacts.persistence.dao.ContactTypesDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContactTypesBs {
    private final ContactTypesDao contactTypesDao;

    public List<ContactType> findActive() {
        return contactTypesDao.findActive();
    }

    public List<ContactType> findAll() {
        return contactTypesDao.findAll();
    }

    public Optional<ContactType> findById(Integer idType) {
        return contactTypesDao.findById(idType);
    }
}
