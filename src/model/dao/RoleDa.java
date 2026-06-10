package model.dao;

import model.entity.Permission;
import model.entity.Role;
import model.tools.ConnectionProvider;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoleDa implements AutoCloseable {
    private final Connection connection;
    List<Role> roleList = new ArrayList<>();
    List<Permission> permissionList = new ArrayList<>();
    Role role;

    public RoleDa() throws SQLException {
        connection = ConnectionProvider.getConnection();
    }

    //SAVE
    public void save(Role role) throws SQLException {
        role.setId(ConnectionProvider.getSequence("Role_seq"));
        PreparedStatement P1 = connection.prepareStatement(
                "insert into Role (roles_id, name) values (?,?)"
        );
        P1.setInt(1, role.getId());
        P1.setString(2, role.getName());
        P1.execute();

        PreparedStatement p2 = connection.prepareStatement(
                "insert into Role_Permission (role_id, permission_id) values (?,?)"
        );
        if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
            for (Permission permission : role.getPermissions()) {
                p2.setInt(1, role.getId());
                p2.setInt(2, permission.getId());
                p2.execute();
            }
        }
    }

    //EDIT
    public void edit(Role role) throws SQLException {
        PreparedStatement P1 = connection.prepareStatement(
                "update Role set name = ? where roles_id = ?"
        );
        P1.setString(1, role.getName());
        P1.setInt(2, role.getId());
        P1.execute();

        PreparedStatement p2 = connection.prepareStatement(
                "delete from Role_Permission where role_id = ?"
        );
        p2.setInt(1, role.getId());
        p2.execute();

        PreparedStatement p3 = connection.prepareStatement(
                "insert into Role_Permission (role_id, permission_id) values (?,?)"
        );
        if (role.getPermissions() != null && !role.getPermissions().isEmpty()) {
            for (Permission permission : role.getPermissions()) {
                p3.setInt(1, role.getId());
                p3.setInt(2, permission.getId());
                p3.execute();
            }
        }
    }

    //DELETE
    public void delete(int id) throws SQLException {
        PreparedStatement P1 = connection.prepareStatement(
                "delete from Role where roles_id = ?"
        );
        P1.setInt(1, id);
        P1.execute();

        PreparedStatement P2 = connection.prepareStatement(
                "delete from Role_Permission where role_id = ?"
        );
        P2.setInt(1, id);
        P2.execute();
    }

    //FIND ALL
    public List<Role> findAll() throws SQLException {
        PreparedStatement P1 = connection.prepareStatement(
                "select * from Role"
        );
        ResultSet resultSet = P1.executeQuery();
        while (resultSet.next()) {
            role = Role.builder()
                    .id(resultSet.getInt("roles_id"))
                    .name(resultSet.getString("name"))
                    .permissions(new ArrayList<>())
                    .build();

            PreparedStatement p2 = connection.prepareStatement(
                    "select * from Permission p join Role_Permission rp on p.permissions_id = rp.permission_id where rp.role_id = ?"
            );
            p2.setInt(1, role.getId());
            ResultSet resultSet2 = p2.executeQuery();
            while (resultSet2.next()) {
                Permission permission = Permission.builder()
                        .id(resultSet2.getInt("permissions_id"))
                        .name(resultSet2.getString("name"))
                        .build();
                permissionList.add(permission);
            }
            role.setPermissions(permissionList);
            roleList.add(role);
            p2.execute();
        }
        P1.execute();
        return roleList;
    }

    //FIND BY ID
    public Role findById(int id) throws SQLException {
        PreparedStatement P1 = connection.prepareStatement(
                "select * from Role where roles_id = ?"
        );
        P1.setInt(1, id);
        ResultSet resultSet = P1.executeQuery();
        if (resultSet.next()) {
            role = Role.builder()
                    .id(resultSet.getInt("roles_id"))
                    .name(resultSet.getString("name"))
                    .permissions(new ArrayList<>())
                    .build();
        }
        P1.execute();

        PreparedStatement P2 = connection.prepareStatement(
                "select * from Permission p join Role_Permission rp on p.permissions_id = rp.permission_id where rp.role_id = ?"
        );
        P2.setInt(1, id);
        ResultSet resultSet2 = P2.executeQuery();
        while (resultSet2.next()) {
            Permission permission = Permission.builder()
                    .id(resultSet2.getInt("permissions_id"))
                    .name(resultSet2.getString("name"))
                    .build();
            permissionList.add(permission);
            role.setPermissions(permissionList);
        }
        P2.execute();
        P1.execute();
        return role;
    }

    //FIND BY NAME
    public Role findByName(String name) throws SQLException {
        PreparedStatement P1 = connection.prepareStatement(
                "select * from Role where name = ?"
        );
        P1.setString(1, name);
        ResultSet resultSet = P1.executeQuery();
        if (resultSet.next()) {
            role = Role.builder()
                    .id(resultSet.getInt("roles_id"))
                    .name(resultSet.getString("name"))
                    .permissions(new ArrayList<>())
                    .build();
        }

        PreparedStatement p2 = connection.prepareStatement(
                "select * from Permission p join Role_Permission rp on p.permissions_id = rp.permission_id where rp.role_id = ?"
        );
        p2.setInt(1, role.getId());
        ResultSet resultSet2 = p2.executeQuery();
        while (resultSet2.next()) {
            Permission permission = Permission.builder()
                    .id(resultSet2.getInt("permissions_id"))
                    .name(resultSet2.getString("name"))
                    .build();
            permissionList.add(permission);
            role.setPermissions(permissionList);
        }
        p2.execute();
        P1.execute();
        return role;
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }
}

