package model.entity;

import com.google.gson.Gson;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import model.entity.enums.Gender;

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class Person {
    private int id;
    private String name;
    private String lastName;
    private Gender gender;
    private int age;
    private String email;
    private User user;

    @Override
    public String toString() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }
}
