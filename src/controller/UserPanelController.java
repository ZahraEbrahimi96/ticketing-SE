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
import lombok.extern.log4j.Log4j;
import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.service.TicketService;


import java.net.URL;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

@Log4j
public class UserPanelController implements Initializable {
    private Alert alert;

    @FXML
    private TextField FByTitleTxt, FByResponderTxt;

    @FXML
    private Button newTicketBtn, FAllBtn;

    @FXML
    private TableView<Ticket> ticketTbl;

    @FXML
    private TableColumn<Ticket, Integer> idCln;

    @FXML
    private TableColumn<Ticket, String> titleCln, typeCln, descriptionCln;

    @FXML
    private TableColumn<Ticket, TicketStatus> statusCln;

    @FXML
    private TableColumn<Ticket, TicketPriority> priorityCln;

    @FXML
    private TableColumn<Ticket, LocalDateTime> createdAtCln, updatedAtCln;

    @FXML
    private TableColumn<Ticket, User> responderCln;

    private User user;

    public void setUser(User user) throws Exception {
        this.user = user;
        reset();
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("User panel initiated");

        newTicketBtn.setOnAction(event -> {
            try {
                Stage stage = new Stage();
                Stage current = (Stage) newTicketBtn.getScene().getWindow();
                current.close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ticketDetail.fxml"));
                Parent root = loader.load();

                TicketDetailController ticketDetailController = loader.getController();
                ticketDetailController.setUser(user);

                stage.setScene(new Scene(root));
                stage.setTitle("New Ticket");
                stage.show();

                log.info("Ticket Detail Loaded Successfully");
            } catch (Exception e) {
                log.error("Loading Ticket Detail Error" + e.getMessage());
                alert = new Alert(Alert.AlertType.ERROR, "Load error" + e.getMessage());
                alert.show();
            }
        });

        FAllBtn.setOnAction(event -> {
            try {
                int id = user.getId();
                showTicketTable(TicketService.getTicketService().findByCreator(id));
                log.info("All Tickets found");
            } catch (Exception e) {
                alert = new Alert(Alert.AlertType.ERROR, "Load error" + e.getMessage());
                alert.show();
                log.error("Find All Error" + e.getMessage());
            }
        });

        ticketTbl.setRowFactory(event -> {
            TableRow<Ticket> row = new TableRow<>();

            row.setOnMouseClicked(event1 -> {
                if (event1.getClickCount() == 2 && !row.isEmpty()) {
                    try {
                        Ticket ticket = ticketTbl.getSelectionModel().getSelectedItem();

                        if (ticket == null) {
                            return;
                        }

                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ticketDetail.fxml"));
                        Parent root = loader.load();

                        TicketDetailController ticketDetailController = loader.getController();
                        ticketDetailController.setTicket(ticket);

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Ticket Detail");
                        stage.show();

                        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Ticket Detail Loading successful");
                        alert.show();
                        log.info("Ticket Detail Loaded Successfully");
                    } catch (Exception e) {
                        log.error("Loading Ticket Detail Error" + e.getMessage());
                        e.printStackTrace();
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Load error: " + e.getMessage());
                        alert.show();
                    }
                }
            });
            return row;
        });

        FByTitleTxt.setOnAction((event) -> {
            try {
                Ticket ticket = TicketService.getTicketService().findByTitle(FByTitleTxt.getText());
                if (ticket != null) {
                    showTicketTable(Collections.singletonList(ticket));
                    log.info("Ticket Searched By Id Successfully" + ticket);
                } else {
                    showTicketTable(Collections.emptyList());
                }
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Ticket\n" + e.getMessage());
                alert.show();
                log.error("Find By Title Error: " + e.getMessage());
            }
        });

        //TODO: CHECK
        FByResponderTxt.setOnKeyReleased((event) -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findByAssignee(Integer.parseInt(FByResponderTxt.getText()));
                if (tickets.isEmpty()) {
                    showTicketTable(Collections.emptyList());
                }
                showTicketTable(tickets);

                log.info("Ticket Searched By Responder Successfully" + FByResponderTxt.getText());
            } catch (Exception e) {
                alert = new Alert(Alert.AlertType.ERROR, "Ticket\n" + e.getMessage());
                alert.show();
                log.error("Find By Responder Error: " + e.getMessage());
            }
        });

    }

    private void showTicketTable(List<Ticket> ticketList) {
        ObservableList<Ticket> ticketObservableList = FXCollections.observableList(ticketList);
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCln.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeCln.setCellValueFactory(new PropertyValueFactory<>("type"));
        descriptionCln.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusCln.setCellValueFactory(new PropertyValueFactory<>("status"));
        priorityCln.setCellValueFactory(new PropertyValueFactory<>("priority"));
        createdAtCln.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtCln.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
        responderCln.setCellValueFactory(new PropertyValueFactory<>("assignedTo"));
        ticketTbl.setItems(ticketObservableList);
    }

    private void reset() throws Exception {
        FByTitleTxt.clear();
        FByResponderTxt.clear();
        showTicketTable(TicketService.getTicketService().findByCreator(user.getId()));
    }
}
