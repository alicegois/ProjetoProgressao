package persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

// Simple singleton factory for JPA EntityManagerFactory.
// - Ensures the EntityManagerFactory for the persistence unit is created only once
// - Other classes (DAOs) call PersistenceFactory.getPersistenceFactory() to obtain the shared factory
// - The factory reads configuration from META-INF/persistence.xml (persistence-unit name "puPortfolioReceitas")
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