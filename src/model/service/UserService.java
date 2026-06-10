package model.service;

import lombok.Getter;

import model.dao.RoleDa;
import model.dao.UserDa;

import model.entity.Role;
import model.entity.User;
import model.tools.PasswordUtil;
import model.tools.Validator;
import org.apache.log4j.Logger;


import java.util.ArrayList;
import java.util.List;

public class UserService implements CRUD<User> {

    private static final Logger log = Logger.getLogger(UserService.class);
    @Getter
    private static UserService userService = new UserService();
    private static PasswordUtil passwordUtil = new PasswordUtil();

    private Validator validator = new Validator();

    private UserService() {
    }

    //REGISTER
    @Override
    public User save(User user) throws Exception {
        try (UserDa userDa = new UserDa()) {
            if (userDa.findByUsername(user.getUsername()) != null) {
                throw new Exception("Username already exists");
            } else {
                Role role = RoleService.getRoleService().findByName("User");
                List<Role> roles = new ArrayList<>();
                roles.add(role);
                user.setActive(true);
                user.setPassword(passwordUtil.hash(user.getPassword()));
                user.setRoles(roles);

                validator.userValidator(user);
                userDa.save(user);
            }
        }
        return user;
    }

    @Override
    public User edit(User user) throws Exception {
        try (UserDa userDa = new UserDa()) {
            validator.userValidator(user);
            return userDa.edit(user);
        }
    }

    @Override
    public void remove(int id) throws Exception {
        try (UserDa userDa = new UserDa()) {
            userDa.delete(id);
        }
    }

    //LOGIN
    public User login(String username, String password) throws Exception {
        try (UserDa userDa = new UserDa()) {
            User loginUser = userDa.findByUsername(username);
            if (loginUser == null) {
                throw new Exception("User not found");
            }
            if (!loginUser.getActive()) {
                throw new Exception("User is not active");
            }
            if (!passwordUtil.verify(password, loginUser.getPassword())) {
                throw new Exception("Invalid password");
            }
            return loginUser;
        }
    }

    //SET ROLE FOR USER
    public void setRole(User user, Role role) throws Exception {
        try (UserDa userDa = new UserDa()) {
            List<Role> roles = new ArrayList<>();
            roles.add(role);
            user.setRoles(roles);
            userDa.edit(user);
        }
    }

    //DEACTIVATE
    public void deactivateUser(int id) throws Exception {
        try (UserDa userDa = new UserDa()) {
            User user = userDa.findById(id);
            if (user == null) throw new Exception("User not found");
            user.setActive(false);
            userDa.edit(user);
        }
    }

    //CHANGE PASSWORD
    public void changePassword(int id, String oldPassword, String newPassword) throws Exception {
        try (UserDa userDa = new UserDa()) {
            User user = userDa.findById(id);
            if (!passwordUtil.verify(oldPassword, user.getPassword())) {
                throw new Exception("Old password doesn't match");
            }

            user.setPassword(passwordUtil.hash(newPassword));
            userDa.edit(user);
        }
    }

    //FIND ALL
    @Override
    public List<User> findAll() throws Exception {
        try (UserDa userDa = new UserDa()) {
            return userDa.findAll();
        }
    }

    //FIND BY ID
    @Override
    public User findById(int id) throws Exception {
        try (UserDa userDa = new UserDa()) {
            return userDa.findById(id);
        }
    }

    //FIND BY USERNAME
    public User findByUsername(String username) throws Exception {
        try (UserDa userDa = new UserDa()) {
            User user = userDa.findByUsername(username);
            return user;
        }
    }

    //FIND BY ROLE NAME
    public List<User> findByRoleName(String roleName) throws Exception {
        try (UserDa userDa = new UserDa()) {
            return userDa.findByRoleName(roleName);
        }
    }
}
