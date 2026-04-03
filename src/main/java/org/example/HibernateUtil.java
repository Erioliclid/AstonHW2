package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {
    private static final Logger logger = LoggerFactory.getLogger(HibernateUtil.class);
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            logger.info("Инициализация Hibernate SessionFactory...");
            SessionFactory factory = new Configuration().configure().buildSessionFactory();
            logger.info("SessionFactory успешно создана");
            return factory;
        } catch (Throwable ex) {
            logger.error("Ошибка при создании SessionFactory", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            logger.info("Закрытие SessionFactory...");
            sessionFactory.close();
            logger.info("SessionFactory закрыта");
        }
    }
}