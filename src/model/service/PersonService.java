package model.service;

import lombok.Getter;
import model.dao.PersonDa;
import model.entity.Person;
import model.tools.Validator;

import java.util.List;
import java.util.Objects;

public class PersonService implements CRUD<Person> {
    @Getter
    private static PersonService personService = new PersonService();

    private Validator validator = new Validator();

    private PersonService() {
    }

    //SAVE
    @Override
    public Person save(Person person) throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            if (person.getUser() == null) {
                throw new Exception("User is not exist");
            }
            validator.personValidator(person);
            personDa.save(person);
        }
        return person;
    }

    //EDIT
    @Override
    public Person edit(Person person) throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            boolean isAdmin = person.getUser().getRoles().stream().anyMatch(role -> Objects.equals(role.getName(), "Admin"));
            if (!isAdmin) {
                throw new Exception("Only admin can update person");
            }
            validator.personValidator(person);
            personDa.edit(person);
        }
        return person;
    }

    //DELETE
    @Override
    public void remove(int id) throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            personDa.findById(id);
        }
    }

    //FIND ALL
    @Override
    public List<Person> findAll() throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            return personDa.findAll();
        }
    }

    //FIND BY ID
    @Override
    public Person findById(int id) throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            return personDa.findById(id);
        }
    }

    //FIND BY EMAIL
    public Person findByEmail(String email) throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            return personDa.findByEmail(email);
        }
    }

    //FIND BY LASTNAME
    public List<Person> findByLastname(String lastname) throws Exception {
        try (PersonDa personDa = new PersonDa()) {
            return personDa.findByLastname(lastname);
        }
    }

}
