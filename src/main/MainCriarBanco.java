package main;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import persistence.PersistenceFactory;

public class MainCriarBanco {

	/*
    public static void main(String[] args) {
        
        EntityManagerFactory emf = PersistenceFactory.getPersistenceFactory();
        EntityManager em = emf.createEntityManager();
        
        em.close();
        emf.close();
    }*/
	
	public static void main(String[] args) {
    	//esse código só cria a pasta do banco: a pasta derby/appEstacionamento.
    	//não haverá nenhuma tabela ainda, pois você ainda vai programar as classes persistentes (com @Entity)
    	EntityManager em = PersistenceFactory.getPersistenceFactory().createEntityManager();
    	em.close();
    	
    }
}
