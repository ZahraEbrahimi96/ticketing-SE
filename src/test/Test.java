package test;

import model.dao.ResponseDa;
import model.dao.RoleDa;
import model.dao.TicketDa;
import model.dao.UserDa;
import model.entity.*;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.service.PersonService;
import model.service.RoleService;
import model.service.TicketService;
import model.service.UserService;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


public class Test {
    public static void main(String[] args) throws Exception {

//        Role role1 = RoleService.getRoleService().findById(5);
//        User User = UserService.getUserService().findById(64);
//        UserService.getUserService().setRole(User, role1);
//        List<Person> personList = PersonService.getPersonService().findAll();
//        List<Person> persons = personList
//                .stream()
//                .filter(person -> person != null && person.getUser() != null)
//                .filter(person -> {
//                    List<Role> roles = person.getUser().getRoles();
//                    if (roles == null || roles.isEmpty()) return false;
//                    boolean hasAdminOrSupporter = roles.stream()
//                            .anyMatch(role -> role.getName().equals("Admin") || role.getName().equals("Supporter"));
//                    return hasAdminOrSupporter;
//                })
//                .collect(Collectors.toList());
//        List<Person> persons = personList
//                .stream()
//                .filter(Objects::nonNull)
//                .filter(person -> person.getUser() !=null)
//                .filter(person -> person.getUser().getRoles() != null)
//                .filter(person -> person.getUser().getRoles()
//                        .stream()
//                        .anyMatch(role -> role.getName().equals("Supporter")))
//                .collect(Collectors.toList());
//
//        System.out.println(persons);

//        for (Person person : personList) {
//            if (person == null)
//                System.out.println("person is null");
//
//            else if (person.getUser() == null)
//                System.out.println("user is null");
//
//            else if (person.getUser().getRoles() == null)
//                System.out.println("roles is null");
//        }

//        Person person = Person.builder()
//                .name("zahra")
//                .age(29)
//                .email("BBB")
//                .gender(Gender.female)
//                .build();
//
//        PersonDa personDa = new PersonDa();
//        personDa.save(person);
////        personDa.findAll().forEach(System.out::println);
//        System.out.println(personDa.findByLastName("ebrahimi"));

//        Permission permission = Permission.builder()
//                .id(1)
//                .name("WRITE")
//                .build();
//        PermissionDa permissionDa = new PermissionDa();
//        Permission permission = permissionDa.findByName("WRITE");
//        Permission permission1 = permissionDa.findByName("READ");

//    Role role4 = Role.builder()
//            .id(10)
//          .name("teacher")
//            .permissions(List.of(permission))
//            .build();
//    Role role3 = Role.builder()
//            .name("customer")
//            .permissions(List.of(permission, permission1))
//            .build();
//        RoleDa roleDa = new RoleDa();
//        Role role = roleDa.findByName("Manager");
//        roleDa.save(role3);
//        System.out.println(roleDa.findByName("student"));
//        System.out.println(roleDa.findByName(role2.getName()));

//        Role role;
//        Role role2;
//
//        Role role2 = roleDa.findById(1);
//        role = roleDa.findById(5);
//        List<Role> roles = new ArrayList<>();
//        roles.add(role2);
//        UserDa userDa = new UserDa();
//
        User user = UserService.getUserService().findById(64);
//        user.getRoles().stream().forEach(System.out::println);

//        List<Ticket> tickets = TicketService.getTicketService().findByCreator(64);
//        tickets.forEach(System.out::println);
//        System.out.println(user);

//        User user = User.builder()
//                .id(63)
//                .username("user")
//                .password("9834876dcfb05cb167a5c24953eba58c4ac89b1adf57f28f2f9d09af107ee8f0")
//                .active(true)
//                .roles(roles)
//                .build();
//        userDa.edit(user);


//
        UserDa userDa = new UserDa();
//        userDa.edit(user);
//        System.out.println(userDa.findByRoleName("Manager"));
//        System.out.println(userDa.findByRoleName("Manager"));
//    userDa.delete(43);


        User user1 = new User();
//        User user2 = new User();
        user1 = userDa.findById(81);
//        Role role = RoleService.getRoleService().findById(3);
//        UserService.getUserService().setRole(user1, role);
//        System.out.println(user1);
//        System.out.println(RoleService.getRoleService().findByName("User"));
//        user2 = userDa.findById(1);


        Ticket ticket = Ticket.builder()
                .title("salam")
                .type("salam")
                .description("salam")
                .status(TicketStatus.IN_PROGRESS)
                .priority(TicketPriority.HIGH)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.of(2026,3,12,1,25))
                .creator(user1)
                .assignedTo(user)
                .build();
//        LocalDateTime startTime = LocalDateTime.of(2026,03,12,01,25,00,000000);
//        LocalDateTime endTime = LocalDateTime.of(2026,04,19,05,11,00,071000);
//
//        TicketService.getTicketService().findByTime(startTime, endTime).forEach(System.out::println);


//        Ticket ticket1 = Ticket.builder()
//                .title("vvvvvvv")
//                .type("vvvv")
//                .description("vvvvvvv")
//                .status(TicketStatus.IN_PROGRESS)
//                .priority(TicketPriority.CRITICAL)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.of(2026,1,26,3,25))
//                .creator(user)
//                .assignedTo(user1)
//                .build();

//        Ticket ticket2 = Ticket.builder()
//                .title("D")
//                .type("D")
//                .description("DD")
//                .status(TicketStatus.IN_PROGRESS)
//                .priority(TicketPriority.HIGH)
//                .createdAt(LocalDateTime.now())
//                .updatedAt(LocalDateTime.now())
//                .creator(user)
//                .build();
//
        TicketDa ticketDa = new TicketDa();
        ticketDa.save(ticket);
//        System.out.println(ticketDa.findUnansweredTickets());
//        Ticket ticket3 = ticketDa.findById(46);
//        TicketService.getTicketService().deleteTicket(46);
//        ticketDa.save(ticket1);
//        ticketDa.save(ticket);
//        ticketDa.save(ticket2);

//        Response response = Response.builder()
//                .message("cccccc")
//                .ticket(ticket)
//                .respondedAt(LocalDateTime.now())
//                .responder(user1)
//                .build();
//
//        Response response1 = Response.builder()
//                .message("cccccc")
//                .ticket(ticket1)
//                .respondedAt(LocalDateTime.now())
//                .responder(user1)
//                .build();

//        Response response2 = Response.builder()
//                .message("cccccc")
//                .ticket(ticket3)
//                .respondedAt(LocalDateTime.now())
//                .responder(user1)
//                .build();
//        ResponseDa responseDa = new ResponseDa();
//        responseDa.save(response);
//        responseDa.save(response1);
//        responseDa.save(response2);
    }
}

