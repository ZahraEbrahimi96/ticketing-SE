package model.dao;

import model.entity.Ticket;
import model.entity.User;
import model.entity.enums.TicketPriority;
import model.entity.enums.TicketStatus;
import model.tools.ConnectionProvider;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TicketDa implements AutoCloseable {
    private final Connection connection;
    private PreparedStatement preparedStatement;
    List<Ticket> ticketList = new ArrayList<>();
    Ticket ticket;

    public TicketDa() throws SQLException {
        connection = ConnectionProvider.getConnectionProvider().getConnection();
    }

    //SAVE
    public void save(Ticket ticket) throws SQLException {
        ticket.setId(ConnectionProvider.getConnectionProvider().getSequence("Ticket_seq"));
        preparedStatement = connection.prepareStatement(
                "insert into Ticket (ticket_id, title, type, description, status, priority, updated_at, creator, created_at, assigned_to) values (?,?,?,?,?,?,?,?,?,?)"
        );
        preparedStatement.setInt(1, ticket.getId());
        preparedStatement.setString(2, ticket.getTitle());
        preparedStatement.setString(3, ticket.getType());
        preparedStatement.setString(4, ticket.getDescription());
        preparedStatement.setString(5, ticket.getStatus().name());
        preparedStatement.setString(6, ticket.getPriority().name());
        preparedStatement.setTimestamp(7, Timestamp.valueOf(ticket.getUpdatedAt()));
        preparedStatement.setInt(8, ticket.getCreator().getId());
        preparedStatement.setTimestamp(9, Timestamp.valueOf(ticket.getCreatedAt()));
        if (ticket.getAssignedTo() != null) {
            preparedStatement.setInt(10, ticket.getAssignedTo().getId());
        } else {
            preparedStatement.setNull(10, Types.NUMERIC);
        }
        preparedStatement.execute();
    }

    //EDIT
    public void edit(Ticket ticket) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "update Ticket set title=?, type=?, description=?, status=?, priority=?, updated_at=?, creator=?, created_at=?, assigned_to=? where ticket_id=?"
        );
        preparedStatement.setString(1, ticket.getTitle());
        preparedStatement.setString(2, ticket.getType());
        preparedStatement.setString(3, ticket.getDescription());
        preparedStatement.setString(4, ticket.getStatus().name());
        preparedStatement.setString(5, ticket.getPriority().name());
        preparedStatement.setTimestamp(6, Timestamp.valueOf(ticket.getUpdatedAt()));
        preparedStatement.setInt(7, ticket.getCreator().getId());
        preparedStatement.setTimestamp(8, Timestamp.valueOf(ticket.getCreatedAt()));
        preparedStatement.setInt(9, ticket.getAssignedTo().getId());
        preparedStatement.setInt(10, ticket.getId());
        preparedStatement.execute();
    }

    //UPDATE STATUS
    public void updateStatus(int ticketId, TicketStatus ticketStatus) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "update Ticket set status=?, updated_at=? where ticket_id=?"
        );
        preparedStatement.setString(1, ticketStatus.name());
        preparedStatement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
        preparedStatement.setInt(3, ticketId);

        preparedStatement.execute();
    }

    //UPDATE ASSIGNEE
    public void updateAssignedTo(int ticketId, int userId) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "update Ticket set assigned_to=?, updated_at=? where ticket_id=?"
        );
        preparedStatement.setInt(1, userId);
        preparedStatement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
        preparedStatement.setInt(3, ticketId);

        preparedStatement.execute();
    }

    //DELETE
    public void delete(int id) throws SQLException {
        PreparedStatement preparedStatement1 = connection.prepareStatement("delete from Response where ticket_id=?");
        preparedStatement1.setInt(1, id);
        preparedStatement1.execute();
        preparedStatement = connection.prepareStatement("delete from Ticket where ticket_id=?");
        preparedStatement.setInt(1, id);
        preparedStatement.execute();
    }

    //FIND ALL
    public List<Ticket> findAll() throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Ticket"
        );
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
            ticketList.add(ticket);
        }
        preparedStatement.execute();
        return ticketList;
    }

    //FIND BY ID
    public Ticket findById(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Ticket where ticket_id=?"
        );
        preparedStatement.setInt(1, id);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
        }
        preparedStatement.execute();
        return ticket;
    }

    //FIND BY TITLE
    public Ticket findByTitle(String title) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Ticket where title=?"
        );
        preparedStatement.setString(1, title);
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
        }
        preparedStatement.execute();
        return ticket;
    }

    //FIND BY ASSIGNEE
    public List<Ticket> findByAssignee(int supporterId) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Ticket where assigned_to=?"
        );
        preparedStatement.setInt(1, supporterId);
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
            ticketList.add(ticket);
        }
        preparedStatement.execute();
        return ticketList;
    }

    //FIND BY CREATOR
    public List<Ticket> findByCreator(int creatorId) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Ticket where creator=?"
        );
        preparedStatement.setInt(1, creatorId);
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
            ticketList.add(ticket);
        }
        preparedStatement.execute();
        return ticketList;
    }

    //FIND BY DATETIME
    public List<Ticket> findByTime(LocalDateTime startTime, LocalDateTime endTime) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select  * from Ticket where created_at >= ? and created_at <= ?"
        );
        preparedStatement.setTimestamp(1, Timestamp.valueOf(startTime));
        preparedStatement.setTimestamp(2, Timestamp.valueOf(endTime));
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
            ticketList.add(ticket);
        }
        preparedStatement.execute();
        return ticketList;
    }

    //FIND UNANSWERED TICKET
    public List<Ticket> findUnansweredTickets() throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Ticket where not exists (select 1 from Response where Response.Ticket_id = Ticket.ticket_id)"
        );
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            ticket = ticket.builder()
                    .id(resultSet.getInt("ticket_id"))
                    .title(resultSet.getString("title"))
                    .type(resultSet.getString("type"))
                    .description(resultSet.getString("description"))
                    .status(TicketStatus.valueOf(resultSet.getString("status")))
                    .priority(TicketPriority.valueOf(resultSet.getString("priority")))
                    .updatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime())
                    .creator(User.builder().id(resultSet.getInt("creator")).build())
                    .createdAt(resultSet.getTimestamp("created_at").toLocalDateTime())
                    .assignedTo(User.builder().id(resultSet.getInt("assigned_to")).build())
                    .build();
            ticketList.add(ticket);
        }
        preparedStatement.execute();
        return ticketList;
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }
}
