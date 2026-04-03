package org.example;
import java.util.List;

public interface UserDao {

    /* save new entity in DB*/
    void saveUser(UserEntity user);

    /* update entity in DB*/
    void updateUser(UserEntity user);

    /* delete entity in DB*/
    void deleteUser(Long id);

    /* find entity in DB by id*/
    UserEntity getUserById(Long id);

    /* show all entity in DB*/
    List<UserEntity> getAllUsers();

    /* find entity in DB by email*/
    UserEntity getUserByEmail(String email);

    /* find entity list in DB by age range */
    List<UserEntity> getUsersByAgeRange(int minAge, int maxAge);

}
