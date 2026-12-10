package mx.ipn.upiicsa.web.contacts.ctrl.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import mx.ipn.upiicsa.web.contacts.bs.entity.ContactMethod;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ContactMethodDto {
    private Integer id;
    private Integer idContact;

    @NotNull(message = "Selecciona un tipo de contacto")
    @Positive(message = "Selecciona un tipo de contacto válido")
    private Integer idType;

    @NotBlank(message = "El valor del medio es obligatorio")
    @Size(max = 255, message = "El valor no puede superar 255 caracteres")
    private String value;

    public static ContactMethodDto fromEntity(ContactMethod entity) {
        return ContactMethodDto.builder()
                .id(entity.getId())
                .idContact(entity.getIdContact())
                .idType(entity.getIdType())
                .value(entity.getValue())
                .build();
    }

    public ContactMethod toEntity() {
        return ContactMethod.builder()
                .id(id)
                .idContact(idContact)
                .idType(idType)
                .value(value)
                .build();
    }
}
