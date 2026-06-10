package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.entity.Response;
import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.service.ResponseService;
import model.service.TicketService;
import model.service.UserService;
import org.apache.log4j.Logger;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

import static jdk.nashorn.internal.runtime.regexp.joni.Config.log;

public class AdminTicketDetailController implements Initializable {

    private static final Logger log = Logger.getLogger(AdminTicketDetailController.class);
    private User user;
    private Ticket ticket;

    public void setUser(User user) {
        this.user = user;
    }

    public void setTicket(Ticket ticket) throws Exception {
        this.ticket = ticket;
        showData();
    }

    @FXML
    private TextField idTxt, titleTxt, typeTxt, creatorTxt, assignedToTxt;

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
    private Button setBtn, deleteBtn, submitBtn;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Admin Ticket Detail initialized!" + ticket);

        for (TicketStatus ts : TicketStatus.values()) {
            statusCmb.getItems().add(ts.name());
        }
        for (TicketPriority tp : TicketPriority.values()) {
            priorityCmb.getItems().add(tp.name());
        }

        setBtn.setOnAction((event) -> {
            try {
                int ticketId = ticket.getId();
                TicketStatus ts = TicketStatus.valueOf(statusCmb.getSelectionModel().getSelectedItem());
                int assignedToId = Integer.parseInt(assignedToTxt.getText());

                TicketService.getTicketService().updateStatus(ticketId, ts);
                TicketService.getTicketService().setAssignTo(ticketId, assignedToId);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Success!");
                alert.show();
                log.info("Ticket Updated Successfully!" + ticket);
            } catch (Exception e) {
                log.error("Ticket Updating Error!" + e.getMessage());
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR, "Set Error!");
                alert.show();
            }
        });

        deleteBtn.setOnAction((event) -> {
            try {
                int ticketId = ticket.getId();
                TicketService.getTicketService().remove(ticketId);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Success!");
                alert.show();
                log.info("Ticket Deleted Successfully!" + ticket);
            } catch (Exception e) {
                log.error("Ticket Deleting Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Delete Error!");
                alert.show();
            }
        });

        submitBtn.setOnAction((event) -> {
            try {
                Response response = Response.builder()
                        .ticket(ticket)
                        .message(messageTxt.getText())
                        .responder(user)
                        .build();
                ResponseService.getResponseService().save(response);
                messageTxt.clear();
                showData();

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Message Submitted\n");
                alert.show();
                log.info("Message Submitted Successfully!" + response);
            } catch (Exception e) {
                log.error("Message Submitting Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Message Submitting Error\n");
                alert.show();
            }
        });
    }

    public void showDataOnTable(List<Response> responses) {
        ObservableList<Response> list = FXCollections.observableList(responses);
        responderCln.setCellValueFactory(new PropertyValueFactory<>("responder"));
        respondedAtCln.setCellValueFactory(new PropertyValueFactory<>("respondedAt"));
        messageCln.setCellValueFactory(new PropertyValueFactory<>("message"));
        responseTbl.setItems(list);
    }

    public void showData() throws Exception {
        idTxt.setText(String.valueOf(ticket.getId()));
        titleTxt.setText(ticket.getTitle());
        typeTxt.setText(ticket.getType());
        creatorTxt.setText(String.valueOf(ticket.getCreator()));
        descriptionTxt.setText(ticket.getDescription());
        assignedToTxt.setText(String.valueOf(ticket.getAssignedTo()));
        statusCmb.getSelectionModel().select(ticket.getStatus().ordinal());
        priorityCmb.getSelectionModel().select(ticket.getPriority().ordinal());
        createDPicker.setValue(LocalDate.from(ticket.getCreatedAt()));
        updateDPicker.setValue(LocalDate.from(ticket.getUpdatedAt()));
        showDataOnTable(ResponseService.getResponseService().findByTicketId(ticket.getId()));
    }

}
