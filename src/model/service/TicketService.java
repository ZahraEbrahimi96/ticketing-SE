package model.service;

import lombok.Getter;
import model.dao.TicketDa;
import model.dao.UserDa;
import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.tools.Validator;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TicketService implements CRUD<Ticket> {
    @Getter
    private static TicketService ticketService = new TicketService();

    private Validator validator = new Validator();

    private TicketService() {
    }

    //CREATE TICKET
    public Ticket save(Ticket ticket) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
//            if (ticket == null || ticket.getTitle().isEmpty()) {
//                throw new IllegalArgumentException("Ticket title cannot be empty");
//            }
            ticket.setStatus(TicketStatus.OPEN);
            ticket.setCreatedAt(LocalDateTime.now());
            ticket.setUpdatedAt(LocalDateTime.now());

            validator.ticketValidator(ticket);
            ticketDa.save(ticket);
        }
        return ticket;
    }

    //EDIT
    public Ticket edit(Ticket ticket) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            if (ticket != null) {
                ticket.setUpdatedAt(LocalDateTime.now());

                validator.ticketValidator(ticket);
                ticketDa.edit(ticket);
            }
            return ticket;
        }
    }

    //UPDATE STATUS
    public void updateStatus(int id, TicketStatus newStatus) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            Ticket ticket = ticketDa.findById(id);
            if (ticket.getStatus() != newStatus) {
                ticketDa.updateStatus(id, newStatus);
            }
        }
    }

    //SET ASSIGNEE
    public void setAssignTo(int ticketId, int userId) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            Ticket ticket = ticketDa.findById(ticketId);
            if (ticket == null) {
                throw new Exception("Ticket is not exist");
            }
            User user = UserService.getUserService().findById(userId);
            boolean isSupporter = user.getRoles().stream().anyMatch(role -> Objects.equals(role.getName(), "Supporter"));
            if (!isSupporter) {
                throw new Exception("User is not a supporter");
            }
            ticketDa.updateAssignedTo(ticketId, userId);
        }
    }

    //DELETE TICKET
    public void remove(int ticketId) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            ticketDa.delete(ticketId);
        }
    }

    //FIND ALL
    public List<Ticket> findAll() throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            return ticketDa.findAll();
        }
    }

    //FIND BY ID
    public Ticket findById(int id) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            return ticketDa.findById(id);
        }
    }

    //FIND BY CREATOR
    public List<Ticket> findByCreator(int creatorId) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            return ticketDa.findByCreator(creatorId);
        }
    }

    //FIND BY ASSIGNEE
    public List<Ticket> findByAssignee(int assigneeId) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            return ticketDa.findByAssignee(assigneeId);
        }
    }

    //FIND BY TITLE
    public Ticket findByTitle(String title) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            return ticketDa.findByTitle(title);
        }
    }

    //FILTER BY STATUS AND PRIORITY
    public List<Ticket> filter(TicketStatus status, TicketPriority priority) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            List<Ticket> tickets = ticketDa.findAll();

            return tickets.stream()
                    .filter(ticket -> ticket.getStatus() == status)
                    .filter(ticket -> ticket.getPriority() == priority)
                    .collect(Collectors.toList());
        }
    }

    //FIND BY STATUS
    public List<Ticket> findByStatus(TicketStatus ticketStatus) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            List<Ticket> tickets = ticketDa.findAll();

            return tickets.stream()
                    .filter(ticket -> ticket.getStatus() == ticketStatus)
                    .collect(Collectors.toList());
        }
    }

    //FIND BY TIME
    public List<Ticket> findByTime(LocalDateTime startTime, LocalDateTime endTime) throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            List<Ticket> tickets = ticketDa.findByTime(startTime, endTime);
            return tickets;
        }
    }

    //FIND UNANSWERED TICKETS
    public List<Ticket> findUnansweredTickets() throws Exception {
        try (TicketDa ticketDa = new TicketDa()) {
            List<Ticket> tickets = ticketDa.findUnansweredTickets();
            return tickets;
        }
    }


}