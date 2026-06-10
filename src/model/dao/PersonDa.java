package model.dao;

import model.entity.Person;
import model.entity.User;
import model.entity.enums.Gender;
import model.service.UserService;
import model.tools.ConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PersonDa implements AutoCloseable {

    private final Connection connection;
    PreparedStatement preparedStatement;
    List<Person> personList = new ArrayList<>();
    Person person;

    public PersonDa() throws SQLException {
        connection = ConnectionProvider.getConnection();
    }

    //SAVE
    public void save(Person person) throws SQLException {
        person.setId(ConnectionProvider.getSequence("Person_seq"));
        preparedStatement = connection.prepareStatement(
                "insert into Person (person_id, name, lastName, gender, age, email, user_id) values (?,?,?,?,?,?,?)"
        );
        preparedStatement.setInt(1, person.getId());
        preparedStatement.setString(2, person.getName());
        preparedStatement.setString(3, person.getLastName());
        preparedStatement.setString(4, person.getGender().name());
        preparedStatement.setInt(5, person.getAge());
        preparedStatement.setString(6, person.getEmail());
        preparedStatement.setInt(7, person.getUser().getId());
        preparedStatement.execute();

    }

    //EDIT
    public void edit(Person person) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "update Person set name=?, lastName=?, gender=?, age=?, email=?, user_id=? where person_id=?"
        );
        preparedStatement.setString(1, person.getName());
        preparedStatement.setString(2, person.getLastName());
        preparedStatement.setString(3, person.getGender().name());
        preparedStatement.setInt(4, person.getAge());
        preparedStatement.setString(5, person.getEmail());
        preparedStatement.setInt(6, person.getUser().getId());
        preparedStatement.setInt(7, person.getId());
        preparedStatement.execute();
    }

    //DELETE
    public void delete(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "delete from Person where person_id=?"
        );
        preparedStatement.setInt(1, person.getId());
        preparedStatement.execute();
    }

    //FIND ALL
    public List<Person> findAll() throws Exception {
        preparedStatement = connection.prepareStatement(
                "select * from Person"
        );
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            int userId = resultSet.getInt("user_id");
            User user = UserService.getUserService().findById(userId);
            person = Person.builder()
                    .id(resultSet.getInt("person_id"))
                    .name(resultSet.getString("name"))
                    .lastName(resultSet.getString("lastName"))
                    .gender(Gender.valueOf(resultSet.getString("gender")))
                    .age(resultSet.getInt("age"))
                    .email(resultSet.getString("email"))
                    .user(user)
                    .build();
            personList.add(person);
        }
        preparedStatement.execute();
        return personList;
    }

    //FIND BY ID
    public Person findById(int id) throws Exception {
        preparedStatement = connection.prepareStatement(
                "select * from Person where person_id=?"
        );
        preparedStatement.setInt(1, id);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            int userId = resultSet.getInt("user_id");
            User user = UserService.getUserService().findById(userId);
            person = Person.builder()
                    .id(resultSet.getInt("person_id"))
                    .name(resultSet.getString("name"))
                    .lastName(resultSet.getString("lastName"))
                    .gender(Gender.valueOf(resultSet.getString("gender")))
                    .age(resultSet.getInt("age"))
                    .email(resultSet.getString("email"))
                    .user(user)
                    .build();
            preparedStatement.execute();
        }
        return person;
    }

    //FIND BY EMAIL
    public Person findByEmail(String email) throws Exception {
        preparedStatement = connection.prepareStatement(
                "select * from Person where email=?"
        );
        preparedStatement.setString(1, email);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            int userId = resultSet.getInt("user_id");
            User user = UserService.getUserService().findById(userId);
            person = Person.builder()
                    .id(resultSet.getInt("person_id"))
                    .name(resultSet.getString("name"))
                    .lastName(resultSet.getString("lastName"))
                    .gender(Gender.valueOf(resultSet.getString("gender")))
                    .age(resultSet.getInt("age"))
                    .email(resultSet.getString("email"))
                    .user(user)
                    .build();
            preparedStatement.execute();
        }
        return person;
    }

    //FIND BY LASTNAME
    public List<Person> findByLastname(String lastName) throws Exception {
        preparedStatement = connection.prepareStatement(
                "select * from Person where lastName like ? order by person_id"
        );
        preparedStatement.setString(1, lastName + "%");
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            int userId = resultSet.getInt("user_id");
            User user = UserService.getUserService().findById(userId);
            person = Person.builder()
                    .id(resultSet.getInt("person_id"))
                    .name(resultSet.getString("name"))
                    .lastName(resultSet.getString("lastName"))
                    .gender(Gender.valueOf(resultSet.getString("gender")))
                    .age(resultSet.getInt("age"))
                    .email(resultSet.getString("email"))
                    .user(user)
                    .build();
            personList.add(person);
        }
        return personList;
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }
}

