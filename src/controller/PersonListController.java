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
import model.entity.Person;
import model.entity.Role;
import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.Gender;
import model.service.PersonService;
import model.service.TicketService;

import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

@Log4j
public class PersonListController implements Initializable {

    @FXML
    private TextField fByIdTxt, fByFamilyTxt, fByEmailTxt;

    @FXML
    private TableView<Person> personTbl;

    @FXML
    private TableColumn<Person, Integer> idCln, ageCln;

    @FXML
    private TableColumn<Ticket, Integer> ticketCln;

    @FXML
    private TableColumn<Person, String> nameCln, familyCln, emailCln, usernameCln;

    @FXML
    private TableColumn<Gender, String> genderCln;

    @FXML
    private Button supportersListBtn, usersListBtn, unansweredBtn;

    List<Person> personList = PersonService.getPersonService().findAll();

    public PersonListController() throws Exception {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        log.info("Person List initialized!");

        try {
            reset();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Loading Error");
            alert.show();
        }

        fByIdTxt.setOnAction(event -> {
            try {
                int id = Integer.parseInt(fByIdTxt.getText());
                Person person = PersonService.getPersonService().findById(id);
                if (person != null) {
                    showDataOnTable(Collections.singletonList(person));
                    log.info("Person find with id successfully: " + id);
                } else {
                    showDataOnTable(Collections.emptyList());
                }
            } catch (Exception e) {
                log.error("Person find with id error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Id Error");
                alert.show();
            }
        });

        fByFamilyTxt.setOnKeyReleased(event -> {
            try {
                String family = fByFamilyTxt.getText();
                List<Person> persons = PersonService.getPersonService().findByLastname(family);
                if (persons != null) {
                    showDataOnTable(persons);
                    log.info("Find persons  By family successfully");
                } else {
                    showDataOnTable(Collections.emptyList());
                }
            } catch (Exception e) {
                log.error("Find persons  By family error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Lastname Error");
                alert.show();
            }
        });

        fByEmailTxt.setOnAction(event -> {
            try {
                String email = fByEmailTxt.getText();
                Person person = PersonService.getPersonService().findByEmail(email);
                if (person != null) {
                    showDataOnTable(Collections.singletonList(person));
                    log.info("Person find By email successfully" + person);
                } else {
                    showDataOnTable(Collections.emptyList());
                }
            } catch (Exception e) {
                log.error("Person find By email error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Find By Email Error");
                alert.show();
            }
        });

        supportersListBtn.setOnAction(event -> {
            try {
                List<Person> persons = personList
                        .stream()
                        .filter(Objects::nonNull)
                        .filter(person -> person.getUser() != null)
                        .filter(person -> person.getUser().getRoles() != null)
                        .filter(person -> person.getUser().getRoles()
                                .stream()
                                .anyMatch(role -> role.getName().equals("Supporter")))
                        .collect(Collectors.toList());
                showDataOnTable(persons);

                log.info("Supporters List supporters successfully");
            } catch (Exception e) {
                log.error("Supporters List supporters error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Supporter List Loading Error");
                alert.show();
            }
        });

        usersListBtn.setOnAction(event -> {
            try {
                List<Person> persons = personList
                        .stream()
                        .filter(person -> person != null && person.getUser() != null)
                        .filter(person -> {
                            List<Role> roles = person.getUser().getRoles();
                            if (roles == null || roles.isEmpty()) return false;
                            boolean hasAdminOrSupporter = roles.stream()
                                    .anyMatch(role -> role.getName().equals("Admin") || role.getName().equals("Supporter"));
                            return hasAdminOrSupporter;
                        })
                        .collect(Collectors.toList());
                showDataOnTable(persons);

                log.info("Users List users successfully");
            } catch (Exception e) {
                log.error("Users List users error!" + e.getMessage());
                Alert alert = new Alert(Alert.AlertType.ERROR, "Users List Loading Error");
                alert.show();
            }
        });

        //TODO: UNANSWERED
//        unansweredBtn.setOnAction(event ->{
//            try {
//                List<Ticket> tickets = TicketService.getTicketService().findUnansweredTickets();
//                if (tickets.isEmpty()) {
//                    showDataOnTable(Collections.emptyList());
//                }
//                List<Person> persons =
//                showDataOnTable(persons);
//            } catch (Exception e) {
//                Alert alert = new Alert(Alert.AlertType.ERROR, "Searching Error!");
//                alert.show();
//            }
//        });

        personTbl.setRowFactory(event -> {
            TableRow<Person> row = new TableRow<>();

            row.setOnMouseClicked(event1 -> {
                if (event1.getClickCount() == 2 && !row.isEmpty()) {
                    try {
                        Person person = personTbl.getSelectionModel().getSelectedItem();

                        if (person == null) {
                            return;
                        }

                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/personDetail.fxml"));
                        Parent root = loader.load();

                        PersonDetailController controller = loader.getController();
                        controller.setPerson(person);

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Person Details");
                        stage.show();

                        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Person Details Loading Successfully");
                        alert.show();
                        log.info("Person Details Loading Successfully" + person);
                    } catch (Exception e) {
                        log.error("Person Details Loading Error!" + e.getMessage());
                        e.printStackTrace();
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Person Details Loading Error");
                        alert.show();
                    }
                }
            });
            return row;
        });

    }

    //TODO: TICKET COUNT AND USERNAME
    public void showDataOnTable(List<Person> personList) {
        ObservableList<Person> personObservableList = FXCollections.observableList(personList);
        idCln.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCln.setCellValueFactory(new PropertyValueFactory<>("name"));
        familyCln.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        genderCln.setCellValueFactory(new PropertyValueFactory<>("gender"));
        ageCln.setCellValueFactory(new PropertyValueFactory<>("age"));
        emailCln.setCellValueFactory(new PropertyValueFactory<>("email"));
        usernameCln.setCellValueFactory(new PropertyValueFactory<>("user"));
        ticketCln.setCellValueFactory(new PropertyValueFactory<>("ticket"));
        personTbl.setItems(personObservableList);
    }

    public void reset() {
        fByIdTxt.clear();
        fByFamilyTxt.clear();
        fByEmailTxt.clear();
        showDataOnTable(personList);
    }
}
