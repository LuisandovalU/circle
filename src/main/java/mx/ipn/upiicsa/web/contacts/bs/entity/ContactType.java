package mx.ipn.upiicsa.web.contacts.bs.entity;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ContactType {
    private Integer id;
    private String name;
    private String description;
    private Boolean active;
}
