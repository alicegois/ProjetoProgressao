package persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class PersistenceFactory {

    private static EntityManagerFactory factory;

    private PersistenceFactory() {
    }

    public static EntityManagerFactory getPersistenceFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory("puPortfolioReceitas");
        }
        return factory;
    }

}