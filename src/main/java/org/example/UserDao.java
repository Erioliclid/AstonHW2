package org.example;

import java.util.List;

public interface UserDao {

    /* save new entity in DB*/
    void saveUser(User user);

    /* update entity in DB*/
    void updateUser(User user);

    /* delete entity in DB*/
    void deleteUser(Long id);

    /* find entity in DB by id*/
    User getUserById(Long id);

    /* show all entity in DB*/
    List<User> getAllUsers();

    /* find entity in DB by email*/
    User getUserByEmail(String email);

}
