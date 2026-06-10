package model.dao;

import model.entity.Response;
import model.entity.Ticket;
import model.entity.User;
import model.tools.ConnectionProvider;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResponseDa implements AutoCloseable {
    Connection connection;
    PreparedStatement preparedStatement;
    List<Response> responseList = new ArrayList<>();
    Response response;

    public ResponseDa() throws SQLException {
        connection = ConnectionProvider.getConnection();
    }

    //SAVE
    public void save(Response response) throws SQLException {
        response.setId(ConnectionProvider.getSequence("Response_seq"));
        preparedStatement = connection.prepareStatement(
                "insert into Response (response_id, message, Ticket_id, responded_at, responder) values (?, ?, ?, ?, ?)"
        );
        preparedStatement.setInt(1, response.getId());
        preparedStatement.setString(2, response.getMessage());
        preparedStatement.setInt(3, response.getTicket().getId());
        preparedStatement.setTimestamp(4, Timestamp.valueOf(response.getRespondedAt()));
        preparedStatement.setInt(5, response.getResponder().getId());
        preparedStatement.execute();
    }

    //EDIT
    public Response edit(Response response) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "update Response set message=?, Ticket_id=?, responded_at=?, responder=? where response_id=?"
        );
        preparedStatement.setString(1, response.getMessage());
        preparedStatement.setInt(2, response.getTicket().getId());
        preparedStatement.setTimestamp(3, Timestamp.valueOf(response.getRespondedAt()));
        preparedStatement.setInt(4, response.getResponder().getId());
        preparedStatement.setInt(5, response.getId());
        preparedStatement.execute();
        return response;
    }

    //DELETE
    public void delete(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "delete from Response where response_id=?"
        );
        preparedStatement.setInt(1, id);
        preparedStatement.execute();
    }

    //FIND ALL
    public List<Response> findAll() throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Response"
        );
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            response = Response.builder()
                    .id(resultSet.getInt("response_id"))
                    .message(resultSet.getString("message"))
                    .ticket(Ticket.builder().id(resultSet.getInt("ticket_id")).build())
                    .respondedAt(resultSet.getTimestamp("responded_at").toLocalDateTime())
                    .responder(User.builder().id(resultSet.getInt("responder")).build())
                    .build();
            responseList.add(response);
        }
        preparedStatement.execute();
        return responseList;
    }

    //FIND BY ID
    public Response findById(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Response where response_id=?"
        );
        preparedStatement.setInt(1, id);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            response = Response.builder()
                    .id(resultSet.getInt("response_id"))
                    .message(resultSet.getString("message"))
                    .ticket(Ticket.builder().id(resultSet.getInt("ticket_id")).build())
                    .respondedAt(resultSet.getTimestamp("responded_at").toLocalDateTime())
                    .responder(User.builder().id(resultSet.getInt("responder")).build())
                    .build();
        }
        preparedStatement.execute();
        return response;
    }

    //FIND BY TICKET ID
    public List<Response> findByTicketId(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Response where ticket_id = ? "
        );
        preparedStatement.setInt(1, id);
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            response = Response.builder()
                    .id(resultSet.getInt("response_id"))
                    .message(resultSet.getString("message"))
                    .ticket(Ticket.builder().id(resultSet.getInt("ticket_id")).build())
                    .respondedAt(resultSet.getTimestamp("responded_at").toLocalDateTime())
                    .responder(User.builder().id(resultSet.getInt("responder")).build())
                    .build();
            responseList.add(response);
        }
        preparedStatement.execute();
        return responseList;
    }


    @Override
    public void close() throws Exception {
        connection.close();
    }
}

