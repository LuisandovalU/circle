package mx.ipn.upiicsa.web.contacts.bs.implementation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.bs.entity.Contact;
import mx.ipn.upiicsa.web.contacts.persistence.dao.ContacsDao;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContactsBs {
    private final ContacsDao contacsDao;

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Contact> getContacts(Integer idUser) {
        return contacsDao.findAllByUser(idUser);
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Optional<Contact> findByIdAndUser(Integer idContact, Integer idUser) {
        return contacsDao.findByIdAndUser(idContact, idUser);
    }

    @Transactional(rollbackOn = Exception.class)
    public Contact create(Contact contact, Integer idUser) {
        contact.setId(null);
        contact.setIdUser(idUser);
        contact.setName(contact.getName().trim());
        contact.setLastName(contact.getLastName().trim());
        contact.setSecondLastName(
                contact.getSecondLastName() != null && !contact.getSecondLastName().isBlank()
                        ? contact.getSecondLastName().trim()
                        : null
        );
        contact.setNickName(contact.getNickName().trim());
        return contacsDao.save(contact);
    }

    @Transactional(rollbackOn = Exception.class)
    public Optional<Contact> update(Integer idContact, Contact updated, Integer idUser) {
        var existingOpt = contacsDao.findByIdAndUser(idContact, idUser);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }
        Contact existing = existingOpt.get();
        existing.setName(updated.getName().trim());
        existing.setLastName(updated.getLastName().trim());
        existing.setSecondLastName(
                updated.getSecondLastName() != null && !updated.getSecondLastName().isBlank()
                        ? updated.getSecondLastName().trim()
                        : null
        );
        existing.setNickName(updated.getNickName().trim());
        return Optional.of(contacsDao.save(existing));
    }

    @Transactional(rollbackOn = Exception.class)
    public boolean delete(Integer idContact, Integer idUser) {
        var existingOpt = contacsDao.findByIdAndUser(idContact, idUser);
        if (existingOpt.isEmpty()) {
            return false;
        }
        contacsDao.deleteById(idContact);
        return true;
    }
}
