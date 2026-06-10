package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import lombok.extern.log4j.Log4j;
import model.entity.Response;
import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.service.ResponseService;
import model.service.TicketService;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

@Log4j
public class SupporterTicketDetailController implements Initializable {

    @FXML
    private TextField idTxt, titleTxt, typeTxt, creatorTxt;

    @FXML
    private TextArea descriptionTxt, messageTxt;

    @FXML
    private ComboBox<String> statusCmb, priorityCmb;

    @FXML
    private DatePicker createDPicker, updateDPicker;

    @FXML
    private TableColumn<Response, Integer> responderCln;

    @FXML
    private TableColumn<Response, LocalDateTime> respondedAtCln;

    @FXML
    private TableColumn<Response, String> messageCln;

    @FXML
    private TableView<Response> responseTbl;

    @FXML
    private Button setBtn, deleteBtn, newTicketSaveBtn, submitBtn;


    private User user;
    private Ticket ticket;
    Alert alert;

    public void setUser(User user) {
        this.user = user;
    }

    public void setTicket(Ticket ticket) throws Exception {
        this.ticket = ticket;
        showData();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Supporter Ticket Details initialize");

        for (TicketStatus ts : TicketStatus.values()) {
            statusCmb.getItems().add(ts.name());
        }
        for (TicketPriority tp : TicketPriority.values()) {
            priorityCmb.getItems().add(tp.name());
        }

        newTicketSaveBtn.setOnAction(event -> {
            try {
                Ticket ticket1 = Ticket.builder()
                        .title(titleTxt.getText())
                        .type(typeTxt.getText())
                        .status(TicketStatus.valueOf(statusCmb.getSelectionModel().getSelectedItem()))
                        .priority(TicketPriority.valueOf(priorityCmb.getSelectionModel().getSelectedItem()))
                        .description(descriptionTxt.getText())
                        .creator(user)
                        .build();
                TicketService.getTicketService().save(ticket1);
                reset();
                log.info("New Ticket Created");
                alert = new Alert(Alert.AlertType.INFORMATION, "New Ticket Created\n" + ticket1);
                alert.show();
            } catch (Exception e) {
                e.printStackTrace();
                alert = new Alert(Alert.AlertType.ERROR, "Ticket Creation Failed\n" + e.getMessage());
                alert.show();
                log.info("Ticket Creation Error" + e.getMessage());
            }
        });

        deleteBtn.setOnAction(event -> {
            try {
                TicketService.getTicketService().remove(Integer.parseInt(idTxt.getText()));

                Stage current = (Stage) deleteBtn.getScene().getWindow();
                current.close();

                log.info("Ticket Deleted");
                alert = new Alert(Alert.AlertType.INFORMATION, "Ticket Deleted");
                alert.show();
            } catch (Exception e) {
                alert = new Alert(Alert.AlertType.ERROR, "Delete Failed\n" + e.getMessage());
                alert.show();
                log.info("Delete Failed" + e.getMessage());
            }
        });

        setBtn.setOnAction((event) -> {
            try {
                int ticketId = ticket.getId();
                TicketStatus ts = TicketStatus.valueOf(statusCmb.getSelectionModel().getSelectedItem());


                TicketService.getTicketService().updateStatus(ticketId, ts);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Success!");
                alert.show();

                log.info("Ticket Updated" + ticket);
            } catch (Exception e) {
                log.error("Updating Ticket Failed" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Set Error!");
                alert.show();
            }
        });

        submitBtn.setOnAction(event -> {
            try {
                Response response = Response.builder()
                        .ticket(ticket)
                        .message(messageTxt.getText())
                        .responder(ticket.getAssignedTo())
                        .build();
                ResponseService.getResponseService().save(response);

                messageTxt.clear();
                showData();

                alert = new Alert(Alert.AlertType.INFORMATION, "Message Submitted\n");
                alert.show();
                log.info("Message Submitted" + response);
            } catch (Exception e) {
                alert = new Alert(Alert.AlertType.ERROR, "Message Submitting Error\n");
                alert.show();
                log.error("Message Submitting Error" + e.getMessage());
            }
        });

    }

    private void showData() throws Exception {
        int ticketId = ticket.getId();
        if (ticket == null) {
            return;
        }
        idTxt.setText(String.valueOf(ticket.getId()));
        titleTxt.setText(ticket.getTitle());
        typeTxt.setText(ticket.getType());
        creatorTxt.setText(String.valueOf(ticket.getCreator()));
        statusCmb.getSelectionModel().select(ticket.getStatus().ordinal());
        createDPicker.setValue(LocalDate.from(ticket.getCreatedAt()));
        updateDPicker.setValue(LocalDate.from(ticket.getUpdatedAt()));
        priorityCmb.getSelectionModel().select(ticket.getPriority().ordinal());
        descriptionTxt.setText(ticket.getDescription());

        List<Response> responses = ResponseService.getResponseService().findByTicketId(ticketId);
        showResponseData(responses);
    }

    private void showResponseData(List<Response> responses) {
        ObservableList<Response> responseObservableList = FXCollections.observableList(responses);
        respondedAtCln.setCellValueFactory(new PropertyValueFactory<>("respondedAt"));
        responderCln.setCellValueFactory(new PropertyValueFactory<>("responder"));
        messageCln.setCellValueFactory(new PropertyValueFactory<>("message"));
        responseTbl.setItems(responseObservableList);
    }

    private void reset() {
        idTxt.clear();
        titleTxt.clear();
        typeTxt.clear();
        descriptionTxt.clear();
        messageTxt.clear();
        creatorTxt.clear();
        statusCmb.getSelectionModel().select(0);
        priorityCmb.getSelectionModel().select(0);
        respondedAtCln.setCellFactory(null);
        responderCln.setCellFactory(null);
        messageCln.setCellFactory(null);
    }
}
