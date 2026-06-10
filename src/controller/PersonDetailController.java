package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.entity.*;
import model.entity.enums.Gender;
import model.service.PersonService;
import model.service.RoleService;
import model.service.TicketService;
import model.service.UserService;
import org.apache.log4j.Logger;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

public class PersonDetailController implements Initializable {

    private static final Logger log = Logger.getLogger(PersonDetailController.class);
    private Person person;

    public void setPerson(Person person) throws Exception {
        this.person = person;
        reset();
    }

    @FXML
    private TextField idTxt, familyTxt, nameTxt, ageTxt, emailTxt, usernameTxt;

    @FXML
    private RadioButton maleRBtn, femaleRBtn, noneRBtn;

    @FXML
    private CheckBox userCheck, adminCheck, supporterChek;

    @FXML
    private TableView<Ticket> ticketTbl;

    @FXML
    private TableColumn<Ticket, String> titleCln, typeCln, statusCln, priorityCln;

    @FXML
    private TableColumn<Ticket, Integer> idCln;

    @FXML
    private TableColumn<Ticket, LocalDateTime> createdAtCln, updatedAtCln;

    @FXML
    private TableColumn<Response, Integer> responsesCln;

    @FXML
    private Button editBtn, deleteBtn;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Person Detail Loading Successful!" + person);
//        try {
//            reset();
//        } catch (Exception e) {
//            Alert alert = new Alert(Alert.AlertType.ERROR, "Load error!");
//            alert.show();
//        }

        editBtn.setOnAction(event -> {
            try {
                User user = person.getUser();

                if (adminCheck.isSelected()) {
                    Role role = RoleService.getRoleService().findByName("Admin");
                    UserService.getUserService().setRole(user, role);
                }
                if (supporterChek.isSelected()) {
                    Role role = RoleService.getRoleService().findByName("Supporter");
                    UserService.getUserService().setRole(user, role);
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Person Edited!");
                alert.show();
                log.info("Person Edited Successfully!" + person);
            } catch (Exception e) {
                log.error("Person Edited Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Person Edit Error!");
                alert.show();
            }
        });

        deleteBtn.setOnAction(event -> {
            try {
                PersonService.getPersonService().remove(person.getId());

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Person Deleted!");
                alert.show();
                clearData();
                log.info("Person Deleted Successfully!" + person);
            } catch (Exception e) {
                log.error("Person Deleted Error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Person Delete Error!");
                alert.show();
            }
        });

    }

    public void showPersonData() {
        idTxt.setText(String.valueOf(person.getId()));
        nameTxt.setText(person.getName());
        familyTxt.setText(person.getLastName());
        ageTxt.setText(String.valueOf(person.getAge()));
        emailTxt.setText(person.getEmail());
        usernameTxt.setText(person.getUser().getUsername());
        if (person.getGender().equals(Gender.male)) {
            maleRBtn.setSelected(true);
        } else if (person.getGender().equals(Gender.female)) {
            femaleRBtn.setSelected(true);
        } else {
            noneRBtn.setSelected(true);
        }

        Set<String> roleName = person.getUser().getRoles()
                .stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        userCheck.setSelected(roleName.contains("User"));

        adminCheck.setSelected(roleName.contains("Admin"));

        supporterChek.setSelected(roleName.contains("Supporter"));
    }

    public void showTicketData(List<Ticket> tickets) {
        ObservableList<Ticket> ticketObservableList = FXCollections.observableList(tickets);
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCln.setCellValueFactory(new PropertyValueFactory<>("title"));
        typeCln.setCellValueFactory(new PropertyValueFactory<>("type"));
        statusCln.setCellValueFactory(new PropertyValueFactory<>("status"));
        priorityCln.setCellValueFactory(new PropertyValueFactory<>("priority"));
        createdAtCln.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtCln.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));
        responsesCln.setCellValueFactory(new PropertyValueFactory<>("responses"));
        ticketTbl.setItems(ticketObservableList);
    }

    public void reset() throws Exception {

        showPersonData();

        if (person.getUser().getRoles() != null && person.getUser().getRoles().stream()
                .anyMatch(role -> role.getName().equals("Supporter") || role.getName().equals("Admin"))) {
            int assigneeId = person.getUser().getId();
            List<Ticket> tickets = TicketService.getTicketService().findByAssignee(assigneeId);
            showTicketData(tickets);
        } else {
            int CreatorId = person.getUser().getId();
            List<Ticket> tickets = TicketService.getTicketService().findByCreator(CreatorId);
            showTicketData(tickets);
        }
    }

    public void clearData() {
        idTxt.clear();
        nameTxt.clear();
        familyTxt.clear();
        ageTxt.clear();
        emailTxt.clear();
        usernameTxt.clear();
        maleRBtn.setSelected(false);
        femaleRBtn.setSelected(false);
        noneRBtn.setSelected(true);
        userCheck.setSelected(true);
        adminCheck.setSelected(false);
        supporterChek.setSelected(false);
        ticketTbl.getItems().clear();
    }
}
