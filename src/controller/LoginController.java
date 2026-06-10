package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import lombok.extern.log4j.Log4j;
import model.entity.Role;
import model.entity.User;
import model.service.UserService;


import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

@Log4j
public class LoginController implements Initializable {

    private Scene scene;
    Stage stage = new Stage();
    private Alert alert;

    @FXML
    private TextField usernameTxt, passwordTxt;

    @FXML
    private Button signinBtn, signupBtn;

    @FXML
    private Label loginErrorTxt;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        log.info("App Started");

        signinBtn.setOnAction(event -> {
            try {
                String username = usernameTxt.getText();
                String password = passwordTxt.getText();

                UserService.getUserService().login(username, password);

                User user = UserService.getUserService().findByUsername(username);
                for (Role role : user.getRoles()) {
                    if (role.getName().equalsIgnoreCase("Admin")) {

                        alert = new Alert(Alert.AlertType.INFORMATION, "Do you like to enter admin panel? ");
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            Stage current = (Stage) signinBtn.getScene().getWindow();
                            current.close();
                            showAdminPanel(user);
                        } else {
                            Stage current = (Stage) signinBtn.getScene().getWindow();
                            current.close();
                            showUserPanel(user);
                        }

                    } else if (role.getName().equalsIgnoreCase("User")) {
                        Stage current = (Stage) signinBtn.getScene().getWindow();
                        current.close();
                        showUserPanel(user);

                    } else if (role.getName().equalsIgnoreCase("Supporter")) {

                        alert = new Alert(Alert.AlertType.INFORMATION, "Do you like to enter supporter panel? ");
                        Optional<ButtonType> result = alert.showAndWait();

                        if (result.isPresent() && result.get() == ButtonType.OK) {
                            Stage current = (Stage) signinBtn.getScene().getWindow();
                            current.close();
                            showSupporterPanel(user);
                        } else {
                            Stage current = (Stage) signinBtn.getScene().getWindow();
                            current.close();
                            showUserPanel(user);
                        }
                    }
                }
                alert = new Alert(Alert.AlertType.INFORMATION, "Login Successful");
                alert.show();
                resetForm();
                log.info(username + " login successfully");
            } catch (Exception e) {
                e.printStackTrace();
                loginErrorTxt.setVisible(true);
                log.error("Login Failed" + e.getMessage());
            }
        });

        signupBtn.setOnAction(event -> {
            try {
                Stage current = (Stage) signinBtn.getScene().getWindow();
                current.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/registration.fxml"));
                Parent root = loader.load();
                stage.setScene(new Scene(root));
                stage.setTitle("Registration");
                stage.show();

//                stage = (Stage) signupBtn.getScene().getWindow();
//                stage.getScene().setRoot(root);
                log.info("Registration Loading");
            } catch (Exception e) {
                e.printStackTrace();
                alert = new Alert(Alert.AlertType.ERROR, "Load error");
                alert.show();
                log.error("Registration Failed" + e.getMessage());
            }
        });
    }

    private void showAdminPanel(User user) {
        try {
            Stage current = (Stage) signinBtn.getScene().getWindow();
            current.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/adminPanel.fxml"));
            Parent root = loader.load();

            AdminPanelController controller = loader.getController();
            controller.setUser(user);

            stage.setScene(new Scene(root));
            stage.setTitle("Admin Panel");
            stage.show();

            log.info("Admin Panel Showed");
        } catch (Exception e) {
            log.info("Admin panel load error" + e.getMessage());
        }
    }

    private void showSupporterPanel(User user) {
        try {
            Stage current = (Stage) signinBtn.getScene().getWindow();
            current.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/supportersTicket.fxml"));
            Parent root = loader.load();

            SupportersTicketController controller = loader.getController();
            controller.setUser(user);

            stage.setScene(new Scene(root));
            stage.setTitle("Supporter Panel");
            stage.show();

            log.info("Supporter Panel Showed");
        } catch (Exception e) {
            e.printStackTrace();
            log.info("Supporter panel load error" + e.getMessage());
        }
    }

    private void showUserPanel(User user) {
        try {
            Stage current = (Stage) signinBtn.getScene().getWindow();
            current.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/userPanel.fxml"));
            Parent root = loader.load();

            UserPanelController controller = loader.getController();
            controller.setUser(user);

            stage.setScene(new Scene(root));
            stage.setTitle("User Panel");
            stage.show();

            log.info("User Panel Showed");
        } catch (Exception e) {
            log.error("User panel load error" + e.getMessage());
        }
    }

    private void resetForm() {
        usernameTxt.clear();
        passwordTxt.clear();
        loginErrorTxt.setVisible(false);
    }

}
