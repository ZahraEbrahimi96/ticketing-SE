package model.service;

import lombok.Getter;
import model.dao.ResponseDa;
import model.entity.Response;
import model.tools.Validator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ResponseService implements CRUD<Response> {
    @Getter
    private static ResponseService responseService = new ResponseService();

    private Validator validator = new Validator();

    private ResponseService() {

    }

    //CREATE RESPONSE
    @Override
    public Response save(Response response) throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
//            boolean hasAccess = response.getResponder().getRoles().stream().anyMatch(role -> Objects.equals(role.getName(), "Supporter"));
//            boolean hasAccess1 = response.getResponder().getRoles().stream().anyMatch(role -> Objects.equals(role.getName(), "User"));
//            if (!hasAccess || !hasAccess1) {
            response.setRespondedAt(LocalDateTime.now());

            validator.responseValidator(response);
            responseDa.save(response);
//            }
        }
        return response;
    }

    //EDIT
    @Override
    public Response edit(Response response) throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
            return responseDa.edit(response);
        }
    }

    //EDIT MESSAGE
    public Response editMessage(int responseId, String newMessage) throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
            Response response = responseDa.findById(responseId);
            if (response == null) {
                throw new Exception("Response not found");
            }
            response.setMessage(newMessage);
            response.setRespondedAt(LocalDateTime.now());
            responseDa.edit(response);

            validator.responseValidator(response);
            return response;
        }
    }

    //DELETE
    @Override
    public void remove(int id) throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
            responseDa.delete(id);
        }
    }

    @Override
    public List<Response> findAll() throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
            return responseDa.findAll();
        }
    }

    //FIND BY ID
    @Override
    public Response findById(int id) throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
            return responseDa.findById(id);
        }
    }

    //FIND BY TICKET ID
    public List<Response> findByTicketId(int ticketId) throws Exception {
        try (ResponseDa responseDa = new ResponseDa()) {
            return responseDa.findByTicketId(ticketId);
        }
    }
}
