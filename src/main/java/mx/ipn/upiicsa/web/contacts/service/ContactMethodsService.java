package mx.ipn.upiicsa.web.contacts.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import mx.ipn.upiicsa.web.contacts.model.ContactMethod;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactMethodJpa;
import mx.ipn.upiicsa.web.contacts.persistence.entity.ContactTypeJpa;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactJpaRepository;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactMethodJpaRepository;
import mx.ipn.upiicsa.web.contacts.persistence.repository.ContactTypeJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reglas de negocio de los medios de contacto (§4.2 de la rúbrica).
 *
 * <p>Todo medio se valida en cascada aquí: el contacto debe pertenecer al
 * usuario en sesión, el tipo debe existir y estar activo, el valor debe
 * cumplir el formato de ese tipo (correo, teléfono, WhatsApp, dirección o
 * web según el nombre en el catálogo) y no puede duplicar el mismo valor con
 * el mismo tipo dentro del mismo contacto. Las lecturas son de solo lectura
 * y las escrituras transaccionales (§5, JPA).</p>
 */
@Service
@RequiredArgsConstructor
public class ContactMethodsService {
    private final ContactMethodJpaRepository methodRepository;
    private final ContactTypeJpaRepository typeRepository;
    private final ContactJpaRepository contactRepository;

    @Transactional(readOnly = true)
    public List<ContactMethod> findByContact(Integer idContact, Integer idUser) {
        if (!contactRepository.existsByIdAndUserId(idContact, idUser)) {
            throw new EntityNotFoundException("Contacto no encontrado o no pertenece a tu cuenta");
        }
        return methodRepository.findWithTypeByContactId(idContact).stream()
                .map(ContactMethodJpa::toEntity).toList();
    }

    @Transactional(readOnly = true)
    public ContactMethod requireByIdAndUser(Integer idMethod, Integer idUser) {
        return findManagedByIdAndUser(idMethod, idUser).toEntity();
    }

    @Transactional(readOnly = true)
    public ContactMethod requireMethodInContact(Integer idMethod, Integer idContact, Integer idUser) {
        ContactMethod method = findManagedByIdAndUser(idMethod, idUser).toEntity();
        if (!method.getIdContact().equals(idContact)) {
            throw new EntityNotFoundException("El medio no pertenece al contacto indicado");
        }
        return method;
    }

    @Transactional
    public ContactMethod create(Integer idContact, Integer idUser, ContactMethod method) {
        if (!contactRepository.existsByIdAndUserId(idContact, idUser)) {
            throw new EntityNotFoundException("Contacto no encontrado o no pertenece a tu cuenta");
        }
        ContactTypeJpa type =
                typeRepository.findById(method.getIdType())
                        .orElseThrow(() -> new EntityNotFoundException("Tipo de contacto no encontrado"));
        if (!Boolean.TRUE.equals(type.getActive())) {
            throw new IllegalArgumentException("Selecciona un tipo de contacto activo válido");
        }
        // Validar formato del valor según el tipo (por nombre del catálogo, no por id fijo)
        validateValueFormat(method.getValue(), type);
        // Verificar duplicados: mismo contacto + mismo tipo + mismo valor (sin importar mayúsculas)
        validateNoDuplicate(idContact, method.getIdType(), method.getValue(), null);
        method.setId(null);
        method.setIdContact(idContact);
        method.setValue(method.getValue() != null ? method.getValue().trim() : null);
        ContactMethodJpa toSave = ContactMethodJpa.fromEntity(method);
        toSave.setContact(contactRepository.getReferenceById(idContact));
        toSave.setType(type); // referencia administrada, no solo el id del catálogo
        ContactMethodJpa saved = methodRepository.save(toSave);
        return saved.toEntity();
    }

    @Transactional
    public ContactMethod update(Integer idMethod, Integer idContact, Integer idUser, ContactMethod updated) {
        // Se modifica la entidad administrada dentro de la transacción, sin reconstruirla.
        ContactMethodJpa managed = findManagedByIdAndUser(idMethod, idUser);
        if (!managed.getContact().getId().equals(idContact)) {
            throw new EntityNotFoundException("El medio no pertenece al contacto indicado");
        }
        ContactTypeJpa type =
                typeRepository.findById(updated.getIdType())
                        .orElseThrow(() -> new EntityNotFoundException("Tipo de contacto no encontrado"));
        if (!Boolean.TRUE.equals(type.getActive())) {
            throw new IllegalArgumentException("Selecciona un tipo de contacto activo válido");
        }
        // Validar formato del valor según el tipo (por nombre del catálogo, no por id fijo)
        validateValueFormat(updated.getValue(), type);
        // Verificar duplicados (excluyendo el método actual)
        validateNoDuplicate(managed.getContact().getId(), updated.getIdType(),
                updated.getValue(), managed.getId());
        managed.setType(type);
        managed.setValue(updated.getValue() != null ? updated.getValue().trim() : null);
        ContactMethodJpa saved = methodRepository.save(managed);
        return saved.toEntity();
    }

    /**
     * Elimina un medio solo si pertenece al contacto indicado en la URL y ese
     * contacto es del usuario en sesión (doble verificación: propiedad y pertenencia).
     */
    @Transactional
    public boolean delete(Integer idMethod, Integer idContact, Integer idUser) {
        var existing = methodRepository.findWithTypeByIdAndContactUserId(idMethod, idUser);
        if (existing.isEmpty() || !existing.get().getContact().getId().equals(idContact)) return false;
        methodRepository.deleteById(idMethod);
        return true;
    }

    /** Solo devuelve el medio si el contacto dueño pertenece al usuario en sesión. */
    private ContactMethodJpa findManagedByIdAndUser(Integer idMethod, Integer idUser) {
        return methodRepository.findWithTypeByIdAndContactUserId(idMethod, idUser)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Medio de contacto no encontrado o no pertenece a tu cuenta"));
    }

    /**
     * Valida el formato del valor según el NOMBRE del tipo en el catálogo
     * {@code cag01_tipo_contacto} (correo, teléfono, WhatsApp, dirección, web),
     * no según un id fijo: así el seed puede reordenarse sin romper la validación.
     *
     * @param value valor capturado en el formulario (puede ser null)
     * @param type  tipo ya validado como existente y activo por el servicio
     * @throws IllegalArgumentException con mensaje en español si el formato no coincide
     */
    private void validateValueFormat(String value,
                                     ContactTypeJpa type) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El valor del medio es obligatorio");
        }
        String val = value.trim();
        String typeName = type.getName() == null ? "" : type.getName().toLowerCase();
        if (typeName.contains("correo")) {
            if (!isValidEmail(val)) {
                throw new IllegalArgumentException(
                        "El correo electrónico tiene un formato inválido. Ejemplo: nombre@dominio.com");
            }
        } else if (typeName.contains("whatsapp")) {
            if (!isValidPhone(val, 8, 15)) {
                throw new IllegalArgumentException(
                        "El número de WhatsApp tiene un formato inválido. Ejemplo: +52 55 1234 5678");
            }
        } else if (typeName.contains("teléfono") || typeName.contains("telefono") || typeName.contains("fax")) {
            if (!isValidPhone(val, 7, 15)) {
                throw new IllegalArgumentException(
                        "El número de teléfono tiene un formato inválido. Ejemplo: +52 55 1234 5678");
            }
        } else if (typeName.contains("dirección") || typeName.contains("direccion")) {
            if (val.length() < 5) {
                throw new IllegalArgumentException("La dirección debe tener al menos 5 caracteres");
            }
        } else if (typeName.contains("web") || typeName.contains("url") || typeName.contains("sitio")) {
            if (!(val.startsWith("http://") || val.startsWith("https://")) || !val.contains(".")) {
                throw new IllegalArgumentException(
                        "La dirección web tiene un formato inválido. Ejemplo: https://ejemplo.com");
            }
        }
        // Tipos futuros no listados: basta con que el valor no esté vacío.
    }

    /**
     * Correo válido sin regex (evita backtracking super-lineal, Sonar S8786):
     * exactamente una {@code @}, local y dominio sin espacios ni vacíos, y un
     * dominio con al menos un punto y etiquetas no vacías (TLD de 2+ letras).
     */
    private boolean isValidEmail(String val) {
        int at = val.indexOf('@');
        if (at <= 0 || at != val.lastIndexOf('@') || at == val.length() - 1) return false;
        String local = val.substring(0, at);
        String domain = val.substring(at + 1);
        if (local.chars().anyMatch(Character::isWhitespace)) return false;
        if (domain.chars().anyMatch(Character::isWhitespace)) return false;
        int lastDot = domain.lastIndexOf('.');
        if (lastDot <= 0 || lastDot == domain.length() - 1) return false;
        for (String label : domain.split("\\.")) {
            if (label.isBlank()) return false;
        }
        String tld = domain.substring(lastDot + 1);
        return tld.length() >= 2 && tld.chars().allMatch(Character::isLetter);
    }

    /** Un teléfono es válido si, quitando espacios/guiones/paréntesis, quedan solo dígitos (con + inicial opcional). */
    private boolean isValidPhone(String val, int minDigits, int maxDigits) {
        String digits = val.replaceAll("[^0-9]", "");
        return val.matches("^[+]?[0-9\\s\\-()]+$") && digits.length() >= minDigits && digits.length() <= maxDigits;
    }

    /**
     * Evita duplicados exactos dentro del mismo contacto: mismo contacto + mismo tipo +
     * mismo valor sin importar mayúsculas. El mismo número puede ser Teléfono móvil y
     * WhatsApp a la vez (como en el seed), pero no dos veces como el mismo tipo.
     */
    private void validateNoDuplicate(Integer idContact, Integer idType, String value, Integer idToExclude) {
        if (idType == null || value == null || value.isBlank()) return;
        String val = value.trim();
        boolean exists = idToExclude == null
                ? methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCase(idContact, idType, val)
                : methodRepository.existsByContactIdAndTypeIdAndValueIgnoreCaseAndIdNot(idContact, idType, val, idToExclude);
        if (exists) {
            throw new IllegalArgumentException(
                    "Ya tienes registrado este mismo valor para este contacto con este tipo. "
                    + "Revisa el medio e intenta con otro valor.");
        }
    }
}
