package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleApp.class);
    private final UserDao userDao;
    private final Scanner scanner;

    public ConsoleApp() {
        this.userDao = new UserDaoImpl();
        this.scanner = new Scanner(System.in);
        logger.info("Консольное приложение запущено");
    }

    public void start() {
        System.out.println("Добро пожаловать в User Management System!");

        while (true) {
            printMenu();
            int choice = readInt("Выберите действие: ");

            try {
                switch (choice) {
                    case 1 -> createUser();
                    case 2 -> findUserById();
                    case 3 -> updateUser();
                    case 4 -> deleteUser();
                    case 5 -> listAllUsers();
                    case 6 -> findUserByEmail();
                    case 0 -> {
                        logger.info("Пользователь завершил работу приложения");
                        System.out.println("До свидания!");
                        return;
                    }
                    default -> {
                        logger.warn("Пользователь выбрал несуществующий пункт меню: {}", choice);
                        System.out.println("Неверный выбор. Попробуйте снова.");
                    }
                }
            } catch (Exception e) {
                logger.error("Непредвиденная ошибка в консольном приложении", e);
                System.out.println("Произошла ошибка. Пожалуйста, попробуйте снова.");
            }

            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("\n=== User Management System ===");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Найти пользователя по ID");
        System.out.println("3. Обновить пользователя");
        System.out.println("4. Удалить пользователя");
        System.out.println("5. Показать всех пользователей");
        System.out.println("6. Найти пользователя по email");
        System.out.println("0. Выход");
        System.out.println("================================");
    }

    private void createUser() {
        System.out.println("\n--- Создание нового пользователя ---");

        try {
            String name = readString("Введите имя: ");
            String email = readString("Введите email: ");
            int age = readInt("Введите возраст: ");

            logger.debug("Попытка создания пользователя: name={}, email={}, age={}", name, email, age);

            UserEntity user = new UserEntity(name, email, age);
            userDao.saveUser(user);

            System.out.println("✅ Пользователь успешно создан!");
            System.out.println("   ID: " + user.getId());
        } catch (Exception e) {
            logger.error("Ошибка при создании пользователя", e);
            System.out.println("❌ Ошибка при создании пользователя: " + e.getMessage());
        }
    }

    private void findUserById() {
        System.out.println("\n--- Поиск пользователя по ID ---");
        Long id = readLong("Введите ID: ");

        try {
            UserEntity user = userDao.getUserById(id);
            if (user != null) {
                System.out.println("✅ Пользователь найден:");
                System.out.println("   " + user);
            } else {
                System.out.println("❌ Пользователь с ID " + id + " не найден");
            }
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя по ID: {}", id, e);
            System.out.println("❌ Ошибка при поиске пользователя");
        }
    }

    private void updateUser() {
        System.out.println("\n--- Обновление пользователя ---");
        Long id = readLong("Введите ID пользователя для обновления: ");

        try {
            UserEntity existingUser = userDao.getUserById(id);
            if (existingUser == null) {
                System.out.println("❌ Пользователь с ID " + id + " не найден");
                return;
            }

            System.out.println("Текущие данные: " + existingUser);
            System.out.println("(Оставьте поле пустым, чтобы не менять)");

            String name = readString("Новое имя (" + existingUser.getName() + "): ");
            if (!name.trim().isEmpty()) {
                existingUser.setName(name);
                logger.debug("Изменено имя пользователя {} на {}", id, name);
            }

            String email = readString("Новый email (" + existingUser.getEmail() + "): ");
            if (!email.trim().isEmpty()) {
                existingUser.setEmail(email);
                logger.debug("Изменён email пользователя {} на {}", id, email);
            }

            String ageInput = readString("Новый возраст (" + existingUser.getAge() + "): ");
            if (!ageInput.trim().isEmpty()) {
                try {
                    int age = Integer.parseInt(ageInput);
                    existingUser.setAge(age);
                    logger.debug("Изменён возраст пользователя {} на {}", id, age);
                } catch (NumberFormatException e) {
                    logger.warn("Некорректный ввод возраста для пользователя {}", id);
                    System.out.println("⚠️ Некорректный возраст, оставляем старый: " + existingUser.getAge());
                }
            }

            userDao.updateUser(existingUser);
            System.out.println("✅ Пользователь успешно обновлён!");
        } catch (Exception e) {
            logger.error("Ошибка при обновлении пользователя с ID: {}", id, e);
            System.out.println("❌ Ошибка при обновлении пользователя");
        }
    }

    private void deleteUser() {
        System.out.println("\n--- Удаление пользователя ---");
        Long id = readLong("Введите ID пользователя для удаления: ");

        try {
            UserEntity user = userDao.getUserById(id);
            if (user == null) {
                System.out.println("❌ Пользователь с ID " + id + " не найден");
                return;
            }

            System.out.println("Вы уверены, что хотите удалить пользователя?");
            System.out.println("   " + user);
            String confirm = readString("Введите 'да' для подтверждения: ");

            if (confirm.equalsIgnoreCase("да")) {
                userDao.deleteUser(id);
                logger.info("Пользователь {} удалён", id);
                System.out.println("✅ Пользователь успешно удалён!");
            } else {
                logger.debug("Удаление пользователя {} отменено", id);
                System.out.println("❌ Удаление отменено");
            }
        } catch (Exception e) {
            logger.error("Ошибка при удалении пользователя с ID: {}", id, e);
            System.out.println("❌ Ошибка при удалении пользователя");
        }
    }

    private void listAllUsers() {
        System.out.println("\n--- Список всех пользователей ---");

        try {
            List<UserEntity> users = userDao.getAllUsers();

            if (users.isEmpty()) {
                System.out.println("📭 Нет пользователей в базе данных");
                logger.debug("Список пользователей пуст");
            } else {
                System.out.println("Найдено пользователей: " + users.size());
                System.out.println();
                for (UserEntity user : users) {
                    System.out.println("   " + user);
                }
                logger.debug("Выведено {} пользователей", users.size());
            }
        } catch (Exception e) {
            logger.error("Ошибка при получении списка пользователей", e);
            System.out.println("❌ Ошибка при получении списка пользователей");
        }
    }

    private void findUserByEmail() {
        System.out.println("\n--- Поиск пользователя по email ---");
        String email = readString("Введите email: ");

        try {
            UserEntity user = userDao.getUserByEmail(email);
            if (user != null) {
                System.out.println("✅ Пользователь найден:");
                System.out.println("   " + user);
            } else {
                System.out.println("❌ Пользователь с email '" + email + "' не найден");
            }
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя по email: {}", email, e);
            System.out.println("❌ Ошибка при поиске пользователя");
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                logger.warn("Пользователь ввёл некорректное число");
                System.out.println("⚠️ Ошибка: введите целое число!");
            }
        }
    }

    private Long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                logger.warn("Пользователь ввёл некорректное число");
                System.out.println("⚠️ Ошибка: введите целое число!");
            }
        }
    }
}