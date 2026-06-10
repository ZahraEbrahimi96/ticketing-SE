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
import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.service.TicketService;
import org.apache.log4j.Logger;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

public class AdminTicketsController implements Initializable {


    private static final Logger log = Logger.getLogger(AdminTicketsController.class);
    @FXML
    TextField FByTitleTxt, FByCreatorTxt, FBySupporterTxt;

    @FXML
    MenuItem fAllMItem, priorityMItem, pendingMItem, closedMItem, resolvedMItem, unansweredMItem;

    @FXML
    TableColumn<Ticket, Integer> idCln, creatorCln;

    @FXML
    TableColumn<Ticket, String> titleCln, typeCln, statusCln, priorityCln, descriptionCln;

    @FXML
    TableColumn<Ticket, LocalDateTime> createdAtCln, updatedAtCln;

    @FXML
    TableView<Ticket> ticketTbl;

    User user;

    public void setUser(User user) throws Exception {
        this.user = user;
        showDataOnTable(TicketService.getTicketService().findAll());
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Admin tickets initialized");

        try {
            reset();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Load Error!");
            alert.show();
        }

        FByTitleTxt.setOnAction((event) -> {
            try {
                Ticket ticket = TicketService.getTicketService().findByTitle(FByTitleTxt.getText());
                if (ticket != null) {
                    showDataOnTable(Collections.singletonList(ticket));
                } else {
                    showDataOnTable(Collections.emptyList());
                }
                log.info("Ticket Found By Title Successfully!" + ticket);
            } catch (Exception e) {
                log.error("Ticket Found By Title Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Ticket Title Error!");
                alert.show();
            }
        });

        FByCreatorTxt.setOnAction((event) -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findByCreator(Integer.parseInt(FByCreatorTxt.getText()));
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Ticket Found By Creator-id Successfully!" + tickets);
            } catch (Exception e) {
                log.error("Ticket Found By Creator-id Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Creator Id Error!");
                alert.show();
            }
        });

        FBySupporterTxt.setOnAction(event -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findByAssignee(Integer.parseInt(FBySupporterTxt.getText()));
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Ticket Found By Assignee-id Successfully!" + tickets);
            } catch (Exception e) {
                log.error("Ticket Found By Assignee-id Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Supporter Id Error!");
                alert.show();
            }
        });

        fAllMItem.setOnAction(event -> {
            try {
                showDataOnTable(TicketService.getTicketService().findAll());
                log.info("Find All Ticket Successfully!");
            } catch (Exception e) {
                log.error("Finding All Ticket  Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find All Tickets Error!");
                alert.show();
            }
        });

        //TODO: CHECK
        priorityMItem.setOnAction(event -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().filter(TicketStatus.IN_PROGRESS, TicketPriority.HIGH);
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Find All Ticket By Priority Successfully!");
            } catch (Exception e) {
                log.error("Finding All Ticket By Priority Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Searching Error!");
                alert.show();
            }
        });

        pendingMItem.setOnAction(event -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findByStatus(TicketStatus.PENDING);
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Find Tickets By Pending-Status Successfully!");
            } catch (Exception e) {
                log.error("Finding Tickets By Pending-Status Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Searching Error!");
                alert.show();
            }
        });

        //TODO: CHECK
        closedMItem.setOnAction(event -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findByStatus(TicketStatus.CLOSED);
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Find Tickets By Closed-Status Successfully!");
            } catch (Exception e) {
                log.error("Finding Tickets By Closed-Status Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Searching Error!");
                alert.show();
            }
        });

        //TODO: CHECK
        resolvedMItem.setOnAction(event -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findByStatus(TicketStatus.RESOLVED);
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Find Tickets By Resolved-Status Successfully!");
            } catch (Exception e) {
                log.error("Finding Tickets By Resolved-Status Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Searching Error!");
                alert.show();
            }
        });

        unansweredMItem.setOnAction(event -> {
            try {
                List<Ticket> tickets = TicketService.getTicketService().findUnansweredTickets();
                if (tickets.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(tickets);
                log.info("Find Unanswered Tickets Successfully!");
            } catch (Exception e) {
                log.error("Finding Unanswered Tickets Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Searching Error!");
                alert.show();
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

                        Stage stage = new Stage();
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/adminTicketDetail.fxml"));
                        Parent root = loader.load();

                        AdminTicketDetailController controller = loader.getController();
                        controller.setUser(user);
                        controller.setTicket(ticket);

                        stage.setScene(new Scene(root));
                        stage.setTitle("Ticket Detail");
                        stage.show();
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

    public void showDataOnTable(List<Ticket> tickets) {
        ObservableList<Ticket> list = FXCollections.observableList(tickets);
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCln.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeCln.setCellValueFactory(new PropertyValueFactory<>("type"));
        statusCln.setCellValueFactory(new PropertyValueFactory<>("status"));
        priorityCln.setCellValueFactory(new PropertyValueFactory<>("priority"));
        descriptionCln.setCellValueFactory(new PropertyValueFactory<>("description"));
        creatorCln.setCellValueFactory(new PropertyValueFactory<>("creator"));
        createdAtCln.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtCln.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
        ticketTbl.setItems(list);
    }

    public void reset() throws Exception {
        FByTitleTxt.clear();
        FByCreatorTxt.clear();
        FBySupporterTxt.clear();
    }
}
