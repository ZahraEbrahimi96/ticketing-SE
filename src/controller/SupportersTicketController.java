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
import model.entity.enums.TicketStatus;
import model.service.TicketService;
import org.apache.log4j.Logger;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class SupportersTicketController implements Initializable {

    private static final Logger log = Logger.getLogger(SupportersTicketController.class);
    @FXML
    private TextField FByTitleTxt, FByCreatorTxt;

    @FXML
    private TableColumn<Ticket, Integer> idCln, creatorCln;

    @FXML
    private TableColumn<Ticket, String> titleCln, typeCln, descriptionCln;

    @FXML
    private TableColumn<TicketStatus, String> statusCln;

    @FXML
    private TableColumn<TicketStatus, String> priorityCln;

    @FXML
    private TableColumn<Ticket, LocalDateTime> createdAtCln, updatedAtCln;

    @FXML
    private TableView<Ticket> ticketTbl;

    @FXML
    private Button FAllBtn;

    private User user;

    public void setUser(User user) throws Exception {
        this.user = user;
        reset();
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Supporters Ticket Initialized");

        FByTitleTxt.setOnAction(event -> {
            try {
                Ticket ticket = TicketService.getTicketService().findByTitle(FByTitleTxt.getText());

                if (ticket == null) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(Collections.singletonList(ticket));

                log.info("Ticket Found By Title Successfully!" + ticket);
            } catch (Exception e) {
                log.error("Ticket Found By Title Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Title Error");
                alert.show();
            }
        });

        FByCreatorTxt.setOnAction(event -> {
            try {
                List<Ticket> ticketList = TicketService.getTicketService().findByCreator(Integer.parseInt(FByCreatorTxt.getText()));

                if (ticketList.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(ticketList);

                log.info("Ticket Found By Creator-id Successfully!");
            } catch (Exception e) {
                log.error("Ticket Found By Creator-id Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Creator Error");
                alert.show();
            }
        });

        FAllBtn.setOnAction(event -> {
            try {
                List<Ticket> ticketList = TicketService.getTicketService().findByAssignee(user.getId());

                if (ticketList.isEmpty()) {
                    showDataOnTable(Collections.emptyList());
                }
                showDataOnTable(ticketList);

                log.info("All Tickets Found Successfully!");
            } catch (Exception e) {
                log.error("Find All Tickets Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find All Error");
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
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/supportersTicketDetail.fxml"));
                        Parent root = loader.load();

                        SupporterTicketDetailController controller = loader.getController();
                        controller.setUser(user);
                        controller.setTicket(ticket);

                        stage.setScene(new Scene(root));
                        stage.setTitle("Ticket Detail");
                        stage.show();

                        log.info("Ticket Detail Loading Successfully!" + ticket);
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


    public void showDataOnTable(List<Ticket> ticketList) throws Exception {
        ObservableList<Ticket> ticketObservableList = FXCollections.observableList(ticketList);
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        creatorCln.setCellValueFactory(new PropertyValueFactory<>("creator"));
        titleCln.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeCln.setCellValueFactory(new PropertyValueFactory<>("type"));
        descriptionCln.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusCln.setCellValueFactory(new PropertyValueFactory<>("status"));
        priorityCln.setCellValueFactory(new PropertyValueFactory<>("priority"));
        createdAtCln.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtCln.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
        ticketTbl.setItems(ticketObservableList);
    }

    public void reset() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.now().with(LocalTime.MAX);
        List<Ticket> tickets = TicketService.getTicketService().findByTime(startTime, endTime);

        List<Ticket> ticketList = tickets.stream()
                .filter(ticket -> ticket.getAssignedTo().getId() == user.getId())
                .collect(Collectors.toList());

        showDataOnTable(ticketList);

    }
}
