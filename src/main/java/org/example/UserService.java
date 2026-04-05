package org.example;

import java.util.List;

public class UserService {
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public UserEntity createUser(String name, String email, int age) {

        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is empty");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email");
        if (age < 0 || age > 150) throw new IllegalArgumentException("Invalid age");
        if (userDao.getUserByEmail(email) != null) {
            throw new IllegalArgumentException("Email already exists");
        }

        UserEntity user = new UserEntity(name, email, age);
        userDao.saveUser(user);
        return user;
    }

    public UserEntity getUserById(Long id) {
        return userDao.getUserById(id);
    }

    public List<UserEntity> getAllUsers() {
        return userDao.getAllUsers();
    }

    public void deleteUser(Long id) {
        userDao.deleteUser(id);
    }
}