package model.service;

import lombok.Getter;
import model.dao.PermissionDa;
import model.entity.Permission;

import java.util.List;

public class PermissionService implements CRUD<Permission> {

    @Getter
    private static PermissionService permissionService = new PermissionService();

    private PermissionService() {
    }

    //CREAT PERMISSION
    @Override
    public Permission save(Permission permission) throws Exception {
        try (PermissionDa permissionDa = new PermissionDa()) {
            permissionDa.save(permission);
        }
        return permission;
    }

    //EDIT
    @Override
    public Permission edit(Permission permission) throws Exception {
        try (PermissionDa permissionDa = new PermissionDa()) {
            permissionDa.edit(permission);
        }
        return permission;
    }

    //DELETE
    @Override
    public void remove(int id) throws Exception {
        try (PermissionDa permissionDa = new PermissionDa()) {
            permissionDa.delete(id);
        }
    }

    //FIND ALL
    public List<Permission> findAll() throws Exception {
        try (PermissionDa permissionDa = new PermissionDa()) {
            return permissionDa.findAll();
        }
    }

    //FIND BY ID
    public Permission findById(int id) throws Exception {
        try (PermissionDa permissionDa = new PermissionDa()) {
            return permissionDa.findById(id);
        }
    }

    //FIND BY NAME
    public Permission findByName(String name) throws Exception {
        try (PermissionDa permissionDa = new PermissionDa()) {
            return permissionDa.findByName(name);
        }
    }
}
