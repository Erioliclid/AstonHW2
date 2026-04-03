package org.example;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

public class UserDaoImpl implements UserDao {
    private static final Logger logger = LoggerFactory.getLogger(UserDaoImpl.class);

    public void saveUser(UserEntity user) {
        Transaction transaction = null;
        logger.debug("Попытка сохранить пользователя: {}", user.getEmail());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            logger.info("Пользователь успешно сохранён. ID: {}, Email: {}", user.getId(), user.getEmail());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                logger.warn("Транзакция откачена");
            }
            logger.error("Ошибка при сохранении пользователя с email: {}", user.getEmail(), e);
        }
    }

    public UserEntity getUserById(Long id) {
        logger.debug("Поиск пользователя по ID: {}", id);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            UserEntity user = session.get(UserEntity.class, id);
            if (user != null) {
                logger.info("Пользователь найден. ID: {}, Email: {}", user.getId(), user.getEmail());
            } else {
                logger.warn("Пользователь с ID {} не найден", id);
            }
            return user;
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя по ID: {}", id, e);
            return null;
        }
    }

    public List<UserEntity> getAllUsers() {
        logger.debug("Запрос всех пользователей");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<UserEntity> query = session.createQuery("FROM UserEntity", UserEntity.class);
            List<UserEntity> users = query.list();
            logger.info("Найдено {} пользователей", users.size());
            return users;
        } catch (Exception e) {
            logger.error("Ошибка при получении всех пользователей", e);
            return List.of();
        }
    }

    public void updateUser(UserEntity user) {
        logger.debug("Попытка обновить пользователя с ID: {}", user.getId());

        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(user);
            transaction.commit();
            logger.info("Пользователь успешно обновлён. ID: {}, Email: {}", user.getId(), user.getEmail());
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                logger.warn("Транзакция откачена");
            }
            logger.error("Ошибка при обновлении пользователя с ID: {}", user.getId(), e);
        }
    }

    public void deleteUser(Long id) {
        logger.debug("Попытка удалить пользователя с ID: {}", id);

        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            UserEntity user = session.get(UserEntity.class, id);
            if (user != null) {
                session.remove(user);
                transaction.commit();
                logger.info("Пользователь успешно удалён. ID: {}, Email: {}", id, user.getEmail());
            } else {
                logger.warn("Пользователь с ID {} не найден для удаления", id);
                transaction.rollback();
            }
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                logger.warn("Транзакция откачена");
            }
            logger.error("Ошибка при удалении пользователя с ID: {}", id, e);
        }
    }

    public UserEntity getUserByEmail(String email) {
        logger.debug("Поиск пользователя по email: {}", email);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<UserEntity> query = session.createQuery("FROM UserEntity WHERE email = :email", UserEntity.class);
            query.setParameter("email", email);
            UserEntity user = query.uniqueResult();
            if (user != null) {
                logger.info("Пользователь найден по email: {}", email);
            } else {
                logger.warn("Пользователь с email {} не найден", email);
            }
            return user;
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя по email: {}", email, e);
            return null;
        }
    }

    public List<UserEntity> getUsersByAgeRange(int minAge, int maxAge) {
        logger.debug("Поиск пользователей в диапазоне возраста: {} - {}", minAge, maxAge);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<UserEntity> query = session.createQuery("FROM UserEntity WHERE age BETWEEN :minAge AND :maxAge", UserEntity.class);
            query.setParameter("minAge", minAge);
            query.setParameter("maxAge", maxAge);
            List<UserEntity> users = query.list();
            logger.info("Найдено {} пользователей в диапазоне возраста {} - {}", users.size(), minAge, maxAge);
            return users;
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователей по возрасту", e);
            return List.of();
        }
    }
}