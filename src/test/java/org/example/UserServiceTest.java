package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserDao userDao;  // Мок-объект DAO
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // инициализируем моки
        userService = new UserService(userDao);
    }

    @Test
    void createUser_shouldSaveUser_whenValid() {
        String name = "Ivan";
        String email = "ivan@mail.ru";
        int age = 25;
        when(userDao.getUserByEmail(email)).thenReturn(null); // такого email нет
        UserEntity user = userService.createUser(name, email, age);
        assertNotNull(user);
        assertEquals(name, user.getName());
        assertEquals(email, user.getEmail());
        assertEquals(age, user.getAge());
        verify(userDao, times(1)).saveUser(any(UserEntity.class));
    }

    @Test
    void createUser_shouldThrowException_whenEmailExists() {
        String email = "existing@mail.ru";
        UserEntity existingUser = new UserEntity("Old", email, 30);
        when(userDao.getUserByEmail(email)).thenReturn(existingUser);
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("New", email, 20));
        verify(userDao, never()).saveUser(any());
    }

    @Test
    void getUserById_shouldReturnUser_whenExists() {
        Long id = 1L;
        UserEntity user = new UserEntity("John", "john@mail.ru", 30);
        user.setId(id);
        when(userDao.getUserById(id)).thenReturn(user);
        UserEntity found = userService.getUserById(id);
        assertNotNull(found);
        assertEquals(id, found.getId());
    }

    @Test
    void getUserById_shouldReturnNull_whenNotExists() {
        when(userDao.getUserById(999L)).thenReturn(null);
        assertNull(userService.getUserById(999L));
    }
}