package view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class WindowsManager {

    public static void showLoginPanel() throws IOException {
        Stage stage = new Stage();
        Scene scene = new Scene(
                FXMLLoader.load(Objects.requireNonNull(WindowsManager.class.getResource("/src/view/login.fxml")))
        );

        stage.setScene(scene);
        stage.setTitle("Login Panel");
        stage.show();
    }

    public static void showRegistrationPanel() throws IOException {
        Stage stage = new Stage();
        Scene scene = new Scene(
                FXMLLoader.load(Objects.requireNonNull(WindowsManager.class.getResource("/src/view/registration.fxml")))
        );

        stage.setScene(scene);
        stage.setTitle("Registration Panel");
        stage.show();
    }

    public static void showUserPanel() throws IOException {
        Stage stage = new Stage();
        Scene scene = new Scene(
                FXMLLoader.load(Objects.requireNonNull(WindowsManager.class.getResource("/src/view/userPanel.fxml")))
        );

        stage.setScene(scene);
        stage.setTitle("User Panel");
        stage.show();
    }

    public static void showTicketDetailPanel() throws IOException {
        Stage stage = new Stage();
        Scene scene = new Scene(
                FXMLLoader.load(Objects.requireNonNull(WindowsManager.class.getResource("/src/view/ticketDetail.fxml")))
        );

        stage.setScene(scene);
        stage.setTitle("Ticket Panel");
        stage.show();
    }
}
