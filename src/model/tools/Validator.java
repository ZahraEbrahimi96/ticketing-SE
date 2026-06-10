package model.tools;

import model.entity.Person;
import model.entity.Response;
import model.entity.Ticket;
import model.entity.User;

import javax.xml.bind.ValidationException;

public class Validator {

    // USER VALIDATION
    public void userValidator(User user) throws Exception {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new ValidationException("Username is required");
        }
        if (!user.getUsername().matches("^[a-zA-Z0-9_]{3,15}$")) {
            throw new ValidationException("Invalid username");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new ValidationException("Password is required");
        }
        if (user.getPassword().length() >= 8 && user.getPassword().length() <= 30) {
            throw new ValidationException("Password must be between 8 and 30 characters");
        }
    }

    // PERSON VALIDATION
    public void personValidator(Person person) throws Exception {
        if (person.getName() == null || person.getName().isEmpty()) {
            throw new ValidationException("Firstname is required");
        }
        if (person.getName().matches("^[a-zA-Z\\s]{3,15}$")) {
            throw new ValidationException("Invalid firstname");
        }
        if (person.getLastName() == null || person.getLastName().isEmpty()) {
            throw new ValidationException("Lastname is required");
        }
        if (person.getLastName().matches("^[a-zA-Z\\s]{3,15}$")) {
            throw new ValidationException("Invalid lastname");
        }
        if (person.getEmail() == null || person.getEmail().isEmpty()) {
            throw new ValidationException("Email is required");
        }
        if (person.getEmail().matches("^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]$")) {
            throw new ValidationException("Invalid email");
        }
    }

    //TICKET VALIDATION
    public void ticketValidator(Ticket ticket) throws Exception {
        if (ticket.getTitle() == null || ticket.getTitle().isEmpty()) {
            throw new ValidationException("Title is required");
        }
        if (ticket.getTitle().matches("^[a-zA-Z\\s]{3,20}$")) {
            throw new ValidationException("Invalid title");
        }
        if (ticket.getType() == null || ticket.getType().isEmpty()) {
            throw new ValidationException("Type is required");
        }
        if (ticket.getType().matches("^[a-zA-Z\\s]{3,20}$")) {
            throw new ValidationException("Type lastname");
        }
        if (ticket.getDescription() == null || ticket.getDescription().isEmpty()) {
            throw new ValidationException("Description is required");
        }
    }

    //RESPONSE VALIDATION
    public void responseValidator(Response response) throws Exception {
        if (response.getMessage() == null || response.getMessage().isEmpty()) {
            throw new ValidationException("Message is required");
        }
    }
}
