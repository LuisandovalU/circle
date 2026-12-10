package mx.ipn.upiicsa.web.contacts.bs.entity;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ContactMethod {
    private Integer id;
    private Integer idContact;
    private Integer idType;
    private String value;
    private ContactType type;
}
