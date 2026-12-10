package mx.ipn.upiicsa.web.contacts.bs.implementation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactMethod;
import mx.ipn.upiicsa.web.contacts.persistence.dao.ContacsDao;
import mx.ipn.upiicsa.web.contacts.persistence.dao.ContactMethodsDao;
import mx.ipn.upiicsa.web.contacts.persistence.dao.ContactTypesDao;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContactMethodsBs {
    private final ContactMethodsDao contactMethodsDao;
    private final ContacsDao contacsDao;
    private final ContactTypesDao contactTypesDao;

    public Optional<ContactMethod> findByIdAndUser(Integer idMethod, Integer idUser) {
        return contactMethodsDao.findByIdAndUser(idMethod, idUser);
    }

    @Transactional(rollbackOn = Exception.class)
    public Optional<ContactMethod> create(Integer idContact, Integer idUser, ContactMethod method) {
        if (contacsDao.findByIdAndUser(idContact, idUser).isEmpty()) {
            return Optional.empty();
        }
        var typeOpt = contactTypesDao.findById(method.getIdType());
        if (typeOpt.isEmpty() || !Boolean.TRUE.equals(typeOpt.get().getActive())) {
            return Optional.empty();
        }
        method.setId(null);
        method.setIdContact(idContact);
        method.setValue(method.getValue().trim());
        return Optional.of(contactMethodsDao.save(method));
    }

    @Transactional(rollbackOn = Exception.class)
    public Optional<ContactMethod> update(Integer idMethod, Integer idUser, ContactMethod updated) {
        var existingOpt = contactMethodsDao.findByIdAndUser(idMethod, idUser);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }
        var typeOpt = contactTypesDao.findById(updated.getIdType());
        if (typeOpt.isEmpty() || !Boolean.TRUE.equals(typeOpt.get().getActive())) {
            return Optional.empty();
        }
        ContactMethod existing = existingOpt.get();
        existing.setIdType(updated.getIdType());
        existing.setValue(updated.getValue().trim());
        return Optional.of(contactMethodsDao.save(existing));
    }

    @Transactional(rollbackOn = Exception.class)
    public boolean delete(Integer idMethod, Integer idUser) {
        if (contactMethodsDao.findByIdAndUser(idMethod, idUser).isEmpty()) {
            return false;
        }
        contactMethodsDao.deleteById(idMethod);
        return true;
    }
}
