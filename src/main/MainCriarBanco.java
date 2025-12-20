package main;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import persistence.PersistenceFactory;

// MainCriarBanco: utilitário simples para forçar a criação/inicialização do banco embutido (Derby)
// - Ao obter um EntityManager via PersistenceFactory, o provider JPA (EclipseLink) inicia e, na
//   configuração atual com ddl-generation=create-tables, as tabelas podem ser criadas automaticamente.
// - Executar esta classe cria a pasta do banco (derby/...) mesmo sem interação adicional.
public class MainCriarBanco {

	public static void main(String[] args) {
    	// Esse código apenas cria a pasta do banco e inicializa a fábrica de EntityManager.
    	// Não há manipulação de entidades aqui.
    	EntityManager em = PersistenceFactory.getPersistenceFactory().createEntityManager();
    	em.close();
    }
}