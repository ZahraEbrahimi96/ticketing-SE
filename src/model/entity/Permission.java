package model.entity;


import lombok.*;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Permission {
    private int id;
    private String name;
}
