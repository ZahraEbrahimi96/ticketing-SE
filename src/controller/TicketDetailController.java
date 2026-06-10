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
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

@Log4j
public class TicketDetailController implements Initializable {

    @FXML
    TextField idTxt, titleTxt, typeTxt;

    @FXML
    TextArea descriptionTxt, messageTxt;

    @FXML
    ComboBox<String> statusCmb, priorityCmb;

    @FXML
    DatePicker createDPicker, updateDPicker;

    @FXML
    Button newTicketSaveBtn, deleteBtn, submitBtn;

    @FXML
    TableView<Response> responseTbl;

    @FXML
    TableColumn<Response, LocalDateTime> respondedAtCln;

    @FXML
    TableColumn<Response, Integer> responderCln;

    @FXML
    TableColumn<Response, String> messageCln;

    private Alert alert;
    private Ticket ticket;
    private User user;

    public void setTicket(Ticket ticket) throws Exception {
        if (ticket == null) {
            throw new Exception("Ticket is null");
        }
        this.ticket = ticket;
        showData();
    }

    public void setUser(User user) throws Exception {
        this.user = user;
    }

    private void showData() throws Exception {
        int ticketId = ticket.getId();
        if (ticket == null) {
            return;
        }
        idTxt.setText(String.valueOf(ticket.getId()));
        titleTxt.setText(ticket.getTitle());
        typeTxt.setText(ticket.getType());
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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("User Ticket Detail initiated");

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

                reset();
                Stage current = (Stage) deleteBtn.getScene().getWindow();
                current.close();

                log.info("Ticket Deleted" + ticket);
                alert = new Alert(Alert.AlertType.INFORMATION, "Ticket Deleted");
                alert.show();
            } catch (Exception e) {
                alert = new Alert(Alert.AlertType.ERROR, "Delete Failed\n" + e.getMessage());
                alert.show();
                log.info("Delete Failed" + e.getMessage());
            }
        });

        submitBtn.setOnAction(event -> {
            try {
                Response response = Response.builder()
                        .ticket(ticket)
                        .message(messageTxt.getText())
                        .responder(ticket.getCreator())
                        .build();
                ResponseService.getResponseService().save(response);

                messageTxt.clear();
                showData();

                alert = new Alert(Alert.AlertType.INFORMATION, "Message Submitted\n" + response);
                alert.show();
                log.info("Message Submitted" + response);
            } catch (Exception e) {
                alert = new Alert(Alert.AlertType.ERROR, "Message Submitting Error\n");
                alert.show();
                log.error("Message Submitting Error" + e.getMessage());
            }
        });

    }

    private void reset() {
        idTxt.clear();
        titleTxt.clear();
        typeTxt.clear();
        descriptionTxt.clear();
        messageTxt.clear();
        statusCmb.getSelectionModel().select(0);
        priorityCmb.getSelectionModel().select(0);
        respondedAtCln.setCellFactory(null);
        responderCln.setCellFactory(null);
        messageCln.setCellFactory(null);
    }
}
