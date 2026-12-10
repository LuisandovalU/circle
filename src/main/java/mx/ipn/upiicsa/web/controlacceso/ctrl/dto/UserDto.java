package mx.ipn.upiicsa.web.controlacceso.ctrl.dto;

import lombok.*;
import mx.ipn.upiicsa.web.controlacceso.bs.entity.User;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class UserDto {
    private Integer id;
    private String name;
    private String lastName;
    private String secondLastName;
    private String username;

    public static UserDto fromEntity(User entity) {
        return UserDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .lastName(entity.getLastName())
                .secondLastName(entity.getSecondLastName())
                .username(entity.getUsername())
                .build();
    }

    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (name != null) sb.append(name);
        if (lastName != null) sb.append(" ").append(lastName);
        if (secondLastName != null && !secondLastName.isBlank()) sb.append(" ").append(secondLastName);
        return sb.toString().trim();
    }
}
