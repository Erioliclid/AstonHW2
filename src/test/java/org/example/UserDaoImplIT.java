package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoImplIT {

    private static SessionFactory testSessionFactory;
    private UserDaoImpl userDao;

    @BeforeAll
    static void init() {
        testSessionFactory = new Configuration()
                .configure("hibernate-test.cfg.xml")
                .buildSessionFactory();
    }

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl();
        userDao.getAllUsers().forEach(u -> userDao.deleteUser(u.getId()));
    }

    @AfterAll
    static void destroy() {
        if (testSessionFactory != null) testSessionFactory.close();
    }

    @Test
    void testSaveAndFindUser() {
        UserEntity user = new UserEntity("Test", "test@test.com", 20);
        userDao.saveUser(user);
        assertNotNull(user.getId());
        UserEntity found = userDao.getUserById(user.getId());
        assertNotNull(found);
        assertEquals("Test", found.getName());
        assertEquals("test@test.com", found.getEmail());
        assertEquals(20, found.getAge());
    }

    @Test
    void testUpdateUser() {
        UserEntity user = new UserEntity("Old", "old@mail.com", 18);
        userDao.saveUser(user);
        user.setName("New");
        user.setAge(19);
        userDao.updateUser(user);
        UserEntity updated = userDao.getUserById(user.getId());
        assertEquals("New", updated.getName());
        assertEquals(19, updated.getAge());
    }

    @Test
    void testDeleteUser() {
        UserEntity user = new UserEntity("ToDelete", "del@mail.com", 25);
        userDao.saveUser(user);
        Long id = user.getId();
        userDao.deleteUser(id);
        assertNull(userDao.getUserById(id));
    }

    @Test
    void testGetAllUsers() {
        userDao.saveUser(new UserEntity("A", "a@mail.com", 20));
        userDao.saveUser(new UserEntity("B", "b@mail.com", 30));
        assertEquals(2, userDao.getAllUsers().size());
    }

    @Test
    void testGetUserByEmail() {
        String email = "unique@mail.com";
        userDao.saveUser(new UserEntity("Unique", email, 22));
        UserEntity found = userDao.getUserByEmail(email);
        assertNotNull(found);
        assertEquals(email, found.getEmail());
    }
}