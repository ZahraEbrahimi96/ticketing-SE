package model.service;

import lombok.Getter;
import model.dao.RoleDa;
import model.entity.Role;

import java.util.List;

public class RoleService implements CRUD<Role> {
    @Getter
    private static RoleService roleService = new RoleService();

    private RoleService() {
    }

    //CREATE ROLE
    @Override
    public Role save(Role role) throws Exception {
        try (RoleDa roleDa = new RoleDa()) {
            roleDa.save(role);
        }
        return role;
    }

    //EDIT
    @Override
    public Role edit(Role role) throws Exception {
        try (RoleDa roleDa = new RoleDa()) {
            roleDa.edit(role);
        }
        return role;
    }

    //DELETE
    @Override
    public void remove(int id) throws Exception {
        try (RoleDa roleDa = new RoleDa()) {
            roleDa.delete(id);
        }
    }

    //FIND ALL
    @Override
    public List<Role> findAll() throws Exception {
        try (RoleDa roleDa = new RoleDa()) {
            return roleDa.findAll();
        }
    }

    //FIND BY ID
    @Override
    public Role findById(int id) throws Exception {
        try (RoleDa roleDa = new RoleDa()) {
            return roleDa.findById(id);
        }
    }

    //FIND BY NAME
    public Role findByName(String name) throws Exception {
        try (RoleDa roleDa = new RoleDa()) {
            return roleDa.findByName(name);
        }
    }

}

