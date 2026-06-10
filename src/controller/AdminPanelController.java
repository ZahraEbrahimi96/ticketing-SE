package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.service.TicketService;
import model.entity.Ticket;
import org.apache.log4j.Logger;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;

public class AdminPanelController implements Initializable {

    private static final Logger log = Logger.getLogger(AdminPanelController.class);
    @FXML
    private TableColumn<Ticket, Integer> idCln;

    @FXML
    private TableColumn<User, Integer> creatorCln;

    @FXML
    private TableColumn<User, String> titleCln, typeCln, descriptionCln;

    @FXML
    private TableColumn<TicketPriority, String> priorityCln;

    @FXML
    private TableColumn<TicketStatus, String> statusCln;

    @FXML
    private TableColumn<Ticket, LocalDateTime> createdAtCln;

    @FXML
    private TableView<Ticket> ticketTable;

    @FXML
    private MenuItem supporterMItem, ticketsMItem, dailyMItem, monthlyMItem;

    User user;
    Stage stage = new Stage();

    public void setUser(User user) throws Exception {
        this.user = user;
        showData();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Admin panel initialized");

        try {
            showData();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Load error" + e.getMessage());
            alert.show();
        }

        supporterMItem.setOnAction(event -> {
            try {
                Stage current = (Stage) ticketTable.getScene().getWindow();
                current.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/personList.fxml"));
                Parent root = loader.load();
                stage.setScene(new Scene(root));
                stage.setTitle("Person List");
                stage.show();

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Person List Loading Successful!");
                alert.show();
                log.info("Person List Loading Successful!");
            } catch (Exception e) {
                log.error("Person List Loading Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Load Error!");
                alert.show();
            }
        });

        ticketsMItem.setOnAction(event -> {
            try {
                Stage current = (Stage) ticketTable.getScene().getWindow();
                current.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/adminTickets.fxml"));
                Parent root = loader.load();
                AdminTicketsController controller = loader.getController();
                controller.setUser(user);
                stage.setScene(new Scene(root));
                stage.setTitle("Ticket List");
                stage.show();

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Ticket List Loading Successful!");
                alert.show();
                log.info("Ticket List Loading Successful!");
            } catch (Exception e) {
                log.error("Ticket List Loading Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Load Error!");
                alert.show();
            }
        });

        ticketTable.setRowFactory(event -> {
            TableRow<Ticket> row = new TableRow<>();

            row.setOnMouseClicked(event1 -> {
                if (event1.getClickCount() == 2 && !row.isEmpty()) {
                    try {
                        Ticket ticket = ticketTable.getSelectionModel().getSelectedItem();

                        if (ticket == null) {
                            return;
                        }

                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/adminTicketDetail.fxml"));
                        Parent root = loader.load();

                        AdminTicketDetailController controller = loader.getController();
                        controller.setTicket(ticket);
                        controller.setUser(user);

                        stage.setScene(new Scene(root));
                        stage.setTitle("Ticket Detail");
                        stage.show();

                        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Ticket Detail Loading Successful!");
                        alert.show();
                        log.info("Ticket Detail Loading Successful!" + ticket);
                    } catch (Exception e) {
                        log.error("Ticket Detail Loading Error!" + e.getMessage());
                        e.printStackTrace();
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Load Error!");
                        alert.show();
                    }
                }
            });
            return row;
        });

    }

    public void showTicketTable(List<Ticket> tickets) {
        ObservableList<Ticket> ticketObservableList = FXCollections.observableList(tickets);
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCln.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeCln.setCellValueFactory(new PropertyValueFactory<>("type"));
        descriptionCln.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusCln.setCellValueFactory(new PropertyValueFactory<>("status"));
        priorityCln.setCellValueFactory(new PropertyValueFactory<>("priority"));
        creatorCln.setCellValueFactory(new PropertyValueFactory<>("creator"));
        createdAtCln.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        ticketTable.setItems(ticketObservableList);
    }

    public void showData() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.now().with(LocalTime.MAX);
        List<Ticket> ticketList = TicketService.getTicketService().findByTime(startTime, endTime);
        showTicketTable(ticketList);
    }
}
