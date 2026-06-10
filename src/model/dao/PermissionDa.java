package model.dao;

import model.entity.Permission;
import model.tools.ConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PermissionDa implements AutoCloseable {
    Connection connection;
    PreparedStatement preparedStatement;
    Permission permission;
    List<Permission> permissionList = new ArrayList<>();

    public PermissionDa() throws SQLException {
        connection = ConnectionProvider.getConnection();
    }

    //SAVE
    public void save(Permission permission) throws SQLException {
        permission.setId(ConnectionProvider.getSequence("Permission_seq"));
        preparedStatement = connection.prepareStatement(
                "insert into Permission (permissions_id, name) values (?, ?)"
        );
        preparedStatement.setInt(1, permission.getId());
        preparedStatement.setString(2, permission.getName());
        preparedStatement.execute();
    }

    //EDIT
    public void edit(Permission permission) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "update Permission set name = ? where permissions_id = ?"
        );
        preparedStatement.setString(1, permission.getName());
        preparedStatement.setInt(2, permission.getId());
        preparedStatement.execute();
    }

    //DELETE
    public void delete(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "delete Permission where permissions_id = ?"
        );
        preparedStatement.setInt(1, id);
        preparedStatement.execute();
    }

    //FIND ALL
    public List<Permission> findAll() throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Permission"
        );
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()) {
            permission = Permission.builder()
                    .id(resultSet.getInt("permissions_id"))
                    .name(resultSet.getString("name"))
                    .build();
            permissionList.add(permission);
        }
        preparedStatement.execute();
        return permissionList;
    }

    //FIND BY ID
    public Permission findById(int id) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Permission where permissions_id = ?"
        );
        preparedStatement.setInt(1, id);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            permission = Permission.builder()
                    .id(resultSet.getInt("permissions_id"))
                    .name(resultSet.getString("name"))
                    .build();
        }
        preparedStatement.execute();
        return permission;
    }

    //FIND BY NAME
    public Permission findByName(String name) throws SQLException {
        preparedStatement = connection.prepareStatement(
                "select * from Permission where name like ?"
        );
        preparedStatement.setString(1, name);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            permission = Permission.builder()
                    .id(resultSet.getInt("permissions_id"))
                    .name(resultSet.getString("name"))
                    .build();
        }
        preparedStatement.execute();
        return permission;
    }


    @Override
    public void close() throws Exception {
        connection.close();
    }
}


