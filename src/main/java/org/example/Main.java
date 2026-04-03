package org.example;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        UserDaoImpl userDao = new UserDaoImpl();
        User user = new User("Name", "Name@gmail.com", 23);
        User user2 = new User("John", "John@gmail.com", 11);
        User user3 = new User("Cyril", "Cyril@gmail.com", 29);
        userDao.saveUser(user);
        userDao.saveUser(user2);
        userDao.saveUser(user3);

        List<User> users = userDao.getAllUsers();
        for (User us : users) {
            System.out.println(us);
        }

        User getuser = userDao.getUserById(2L);
        getuser.setName("Jessica");
        userDao.updateUser(getuser);
        System.out.println();
        for (User us : userDao.getAllUsers()) {
            System.out.println(us);
        }

        getuser = userDao.getUserByEmail("John@gmail.com");
        System.out.println(getuser);

        userDao.deleteUser(10L);
        System.out.println();
        for (User us : userDao.getAllUsers()) {
            System.out.println(us);
        }

    }
}