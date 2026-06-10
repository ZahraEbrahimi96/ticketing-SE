package model.dao;

import model.entity.Role;
import model.entity.User;
import model.tools.ConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDa implements AutoCloseable {
    private final Connection connection;
    List<User> userList = new ArrayList<>();
    List<Role> roleList = new ArrayList<>();
    User user;

    public UserDa() throws SQLException {
        connection = ConnectionProvider.getConnection();
    }

    //SAVE
    public void save(User user) throws SQLException {
        user.setId(ConnectionProvider.getSequence("user_seq"));
        PreparedStatement P1 = connection.prepareStatement(
                "insert into Users (users_id, username, password, active) values (?, ?, ?, ?)"
        );
        P1.setInt(1, user.getId());
        P1.setString(2, user.getUsername());
        P1.setString(3, user.getPassword());
        P1.setBoolean(4, user.getActive());
        P1.execute();

        PreparedStatement P2 = connection.prepareStatement(
                "insert into Users_Role (user_id, role_id) values (?, ?)"
        );
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            for (Role r : user.getRoles()) {
                P2.setInt(1, user.getId());
                P2.setInt(2, r.getId());
                P2.execute();
            }
        }
    }

    //EDIT
    public User edit(User user) throws SQLException {
        PreparedStatement P1 = connection.prepareStatement(
                "update Users set username=?, password=?, active=? where users_id=?"
        );
        P1.setString(1, user.getUsername());
        P1.setString(2, user.getPassword());
        P1.setBoolean(3, user.getActive());
        P1.setInt(4, user.getId());
        P1.execute();

        PreparedStatement P2 = connection.prepareStatement(
                "delete from Users_Role where user_id=?"
        );
        P2.setInt(1, user.getId());
        P2.execute();

        PreparedStatement P3 = connection.prepareStatement(
                "insert into Users_Role (user_id, role_id) values (?, ?)"
        );
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            for (Role r : user.getRoles()) {
                P3.setInt(1, user.getId());
                P3.setInt(2, r.getId());
                P3.execute();
            }
        }
        return user;
    }

    //DELETE
    public void delete(int id) throws SQLException {
        PreparedStatement p1 = connection.prepareStatement(
                "delete from Users where users_id=?"
        );
        p1.setInt(1, id);
        p1.execute();
        PreparedStatement p2 = connection.prepareStatement(
                "delete from Users_Role where user_id=?"
        );
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            p2.setInt(1, id);
            p2.execute();
        }
    }

    //FIND ALL
    public List<User> findAll() throws SQLException {
        PreparedStatement p1 = connection.prepareStatement(
                "select * from Users"
        );
        ResultSet resultSet = p1.executeQuery();
        while (resultSet.next()) {
            user = User.builder()
                    .id(resultSet.getInt("users_id"))
                    .username(resultSet.getString("username"))
                    .password(resultSet.getString("password"))
                    .active(resultSet.getBoolean("active"))
                    .roles(new ArrayList<>())
                    .build();

            PreparedStatement p2 = connection.prepareStatement(
                    "select * from Role r join Users_Role ur on r.roles_id = ur.role_id where ur.user_id = ?"
            );
            p2.setInt(1, user.getId());
            ResultSet resultSet2 = p2.executeQuery();
            while (resultSet2.next()) {
                Role role = Role.builder()
                        .id(resultSet2.getInt("roles_id"))
                        .name(resultSet2.getString("name"))
                        .build();
                roleList.add(role);
            }
            user.setRoles(roleList);
            userList.add(user);
            p2.execute();
        }
        p1.execute();
        return userList;
    }

    //FIND BY ID
    public User findById(int id) throws SQLException {
        PreparedStatement p1 = connection.prepareStatement(
                "select * from Users where users_id=?"
        );
        p1.setInt(1, id);
        ResultSet resultSet = p1.executeQuery();
        if (resultSet.next()) {
            user = User.builder()
                    .id(resultSet.getInt("users_id"))
                    .username(resultSet.getString("username"))
                    .password(resultSet.getString("password"))
                    .active(resultSet.getBoolean("active"))
                    .roles(new ArrayList<>())
                    .build();
        }
        p1.execute();

        PreparedStatement p2 = connection.prepareStatement(
                "select * from Role r join Users_Role ur on r.roles_id = ur.role_id where ur.user_id = ?"
        );
        p2.setInt(1, id);
        ResultSet resultSet2 = p2.executeQuery();
        while (resultSet2.next()) {
            Role role = Role.builder()
                    .id(resultSet2.getInt("roles_id"))
                    .name(resultSet2.getString("name"))
                    .build();
            user.getRoles().add(role);
        }
        return user;
    }

    //FIND BY USERNAME
    public User findByUsername(String username) throws SQLException {
        PreparedStatement p1 = connection.prepareStatement(
                "select * from Users where username =?"
        );
        p1.setString(1, username);
        ResultSet resultSet = p1.executeQuery();
        if (resultSet.next()) {
            user = User.builder()
                    .id(resultSet.getInt("users_id"))
                    .username(resultSet.getString("username"))
                    .password(resultSet.getString("password"))
                    .active(resultSet.getBoolean("active"))
                    .roles(new ArrayList<>())
                    .build();

            p1.execute();
            PreparedStatement p2 = connection.prepareStatement(
                    "select * from Role r join Users_Role ur on r.roles_id = ur.role_id where ur.user_id = ?"
            );
            p2.setInt(1, user.getId());
            ResultSet resultSet2 = p2.executeQuery();
            while (resultSet2.next()) {
                Role role = Role.builder()
                        .id(resultSet2.getInt("roles_id"))
                        .name(resultSet2.getString("name"))
                        .build();
                user.getRoles().add(role);
            }
        }
        return user;
    }

    //FIND BY ROLE NAME
    public List<User> findByRoleName(String roleName) throws SQLException {
        PreparedStatement p1 = connection.prepareStatement(
                "select * from Users u join Users_Role ur on u.users_id = ur.User_id join Role r on ur.role_id = r.roles_id where r.name = ?"
        );
        p1.setString(1, roleName);
        ResultSet resultSet1 = p1.executeQuery();
        if (resultSet1.next()) {
            while (resultSet1.next()) {
                user = User.builder()
                        .id(resultSet1.getInt("users_id"))
                        .username(resultSet1.getString("username"))
                        .password(resultSet1.getString("password"))
                        .active(resultSet1.getBoolean("active"))
                        .roles(new ArrayList<>())
                        .build();

                PreparedStatement p2 = connection.prepareStatement(
                        "select * from Role r join Users_Role ur on r.roles_id = ur.role_id where ur.user_id = ?"
                );
                p2.setInt(1, user.getId());
                ResultSet resultSet2 = p2.executeQuery();
                while (resultSet2.next()) {
                    Role role = Role.builder()
                            .id(resultSet2.getInt("roles_id"))
                            .name(resultSet2.getString("name"))
                            .build();
                    roleList.add(role);
                }
                user.setRoles(roleList);
                userList.add(user);
                p2.execute();
            }
        }
        p1.execute();
        return userList;
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }
}
