package mx.ipn.upiicsa.web.contacts.bs.entity;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class Contact {
    private Integer id;
    private Integer idUser;
    private String name;
    private String lastName;
    private String secondLastName;
    private String nickName;
    @Builder.Default
    private List<ContactMethod> methods = new ArrayList<>();

    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (name != null && !name.isBlank()) sb.append(name.trim());
        if (lastName != null && !lastName.isBlank()) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(lastName.trim());
        }
        if (secondLastName != null && !secondLastName.isBlank()) {
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(secondLastName.trim());
        }
        return sb.toString();
    }

    public String getInitials() {
        String a = (name != null && !name.isBlank()) ? name.trim().substring(0, 1) : "";
        String b = (lastName != null && !lastName.isBlank()) ? lastName.trim().substring(0, 1) : "";
        String res = (a + b).toUpperCase();
        return res.isEmpty() ? "C" : res;
    }
}
