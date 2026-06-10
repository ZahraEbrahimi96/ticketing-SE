package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lombok.extern.log4j.Log4j;
import model.entity.Person;
import model.entity.User;
import model.entity.enums.Gender;
import model.service.PersonService;
import model.service.UserService;

import java.net.URL;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

@Log4j
public class RegistrationController implements Initializable {

    @FXML
    private TextField nameTxt, FamilyTxt, ageTxt, emailTxt, usernameTxt, passwordTxt;

    @FXML
    private RadioButton maleRBtn, femaleRBtn, noneRBtn;

    @FXML
    private ToggleGroup genderToggle;

    @FXML
    private Button saveBtn;

    private Alert alert;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Registration Panel Initiated..");

        try {
            reset();
        } catch (Exception e) {
            alert = new Alert(Alert.AlertType.ERROR, "Loading Error" + e.getMessage());
            alert.show();
        }
        saveBtn.setOnAction(event -> {
            try {
                RadioButton selectedGender = (RadioButton) genderToggle.getSelectedToggle();
                User user = User.builder()
                        .username(usernameTxt.getText())
                        .password(passwordTxt.getText())
                        .build();
                User user1 = UserService.getUserService().findByUsername(user.getUsername());

                Person person = Person.builder()
                        .name(nameTxt.getText())
                        .lastName(FamilyTxt.getText())
                        .gender(Gender.valueOf(selectedGender.getText().toLowerCase()))
                        .age(Integer.valueOf(ageTxt.getText()))
                        .email(emailTxt.getText())
                        .user(user)
                        .build();
                Person person1 = PersonService.getPersonService().findByEmail(person.getEmail());

                if (user1 != null) {
                    alert = new Alert(Alert.AlertType.ERROR, "This username is already exist!!");
                    alert.show();
                } else if
                (person1 != null) {
                    alert = new Alert(Alert.AlertType.ERROR, "This email is already exist!!");
                    alert.show();
                } else {

                    UserService.getUserService().save(user);
                    PersonService.getPersonService().save(person);

                    Stage stage = new Stage();
                    Stage current = (Stage) saveBtn.getScene().getWindow();
                    current.close();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
                    Parent root = loader.load();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Login");
                    stage.show();
                    log.info("Login Loading");

                    alert = new Alert(Alert.AlertType.INFORMATION, "Registration Successful!");
                    alert.show();
                    log.info("Registration Successful");
                }

            } catch (Exception e) {
                e.printStackTrace();
                alert = new Alert(Alert.AlertType.ERROR, "Registration Failed!" + e.getMessage());
                alert.show();
                log.info("Registration Failed!" + e.getMessage());
            }
        });
    }

    private void reset() {
        nameTxt.clear();
        FamilyTxt.clear();
        ageTxt.clear();
        emailTxt.clear();
        usernameTxt.clear();
        passwordTxt.clear();
        maleRBtn.setSelected(true);
        femaleRBtn.setSelected(false);
        noneRBtn.setSelected(false);
    }
}
