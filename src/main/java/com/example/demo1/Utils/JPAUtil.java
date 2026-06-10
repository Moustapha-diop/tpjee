package com.example.demo1.Utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {
    // "default" doit correspondre au <persistence-unit name="..."> de ton persistence.xml
    private static final EntityManagerFactory factory = Persistence.createEntityManagerFactory("tpjee");

    public static EntityManager getEntityManager() {
        return factory.createEntityManager();
    }

    public static void shutdown() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}