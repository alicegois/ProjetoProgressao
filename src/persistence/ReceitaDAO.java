package persistence;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import model.Receita;

// DAO for Receita entity.
// Responsibilities:
// - Implement basic CRUD operations using JPA EntityManager
// - Manage transactions for each operation (begin/commit/close)
// - Provide helper queries to search by name (contains and exact match)
public class ReceitaDAO implements InterfaceDAO<Receita> {

    private static final EntityManagerFactory factory = PersistenceFactory.getPersistenceFactory();

    @Override
    public void criar(Receita objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(objeto);
            entityManager.getTransaction().commit();
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
    }

    @Override
    public void atualizar(Receita objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.merge(objeto);
            entityManager.getTransaction().commit();
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
    }

    @Override
    public void remover(Receita objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Receita objetoPersistente = entityManager.find(Receita.class, objeto.getId());
            if (objetoPersistente != null) {
                entityManager.remove(objetoPersistente);
            }
            entityManager.getTransaction().commit();
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
    }

    @Override
    public Receita buscar(Long id) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            return entityManager.find(Receita.class, id);
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
        return null;
    }

    @Override
    public List<Receita> buscarTodos() {
        EntityManager entityManager = factory.createEntityManager();
        try {
            Query q = entityManager.createQuery("select r from Receita r");
            return q.getResultList();
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
        return null;
    }

    // Additional helper: busca receitas cujo nome contenha o termo (case-insensitive)
    public List<Receita> buscarPorNome(String termo) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            if (termo == null || termo.trim().isEmpty()) {
                return java.util.Collections.emptyList();
            }
            Query q = entityManager.createQuery("select r from Receita r where lower(r.nome) like :term");
            q.setParameter("term", "%" + termo.toLowerCase() + "%");
            return q.getResultList();
        } catch (PersistenceException e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        } finally {
            entityManager.close();
        }
    }

    // Additional helper: encontra uma receita pelo nome exato (case-insensitive) retornando Optional
    public Optional<Receita> buscarPorNomeExato(String nome) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            Query q = entityManager.createQuery("select r from Receita r where upper(r.nome) = upper(:nomeParam)");
            q.setParameter("nomeParam", nome);
            List<Receita> resultados = q.getResultList();
            return resultados.stream().findFirst();
        } catch (PersistenceException e) {
            e.printStackTrace();
            return Optional.empty();
        } finally {
            entityManager.close();
        }
    }

}