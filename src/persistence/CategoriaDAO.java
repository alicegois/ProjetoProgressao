package persistence;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import model.Categoria;

public class CategoriaDAO implements InterfaceDAO<Categoria> {

    private static final EntityManagerFactory factory = PersistenceFactory.getPersistenceFactory();

    @Override
    public void criar(Categoria objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(objeto);
            entityManager.getTransaction().commit();
        } catch (PersistenceException e) {
            e.printStackTrace();
            try { if (entityManager.getTransaction().isActive()) entityManager.getTransaction().rollback(); } catch (Exception ex) { }
            throw e; 
        } finally {
            entityManager.close();
        }
    }

    @Override
    public void atualizar(Categoria objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.merge(objeto);
            entityManager.getTransaction().commit();
        } catch (PersistenceException e) {
            e.printStackTrace();
            try { if (entityManager.getTransaction().isActive()) entityManager.getTransaction().rollback(); } catch (Exception ex) { }
            throw e;
        } finally {
            entityManager.close();
        }
    }

    @Override
    public void remover(Categoria objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
           
            Query countQuery = entityManager.createQuery("select count(r) from Receita r where r.categoria.id = :cid");
            countQuery.setParameter("cid", objeto.getId());
            Long vinculadas = (Long) countQuery.getSingleResult();
            if (vinculadas != null && vinculadas > 0) {
               
                entityManager.getTransaction().rollback();
                throw new PersistenceException("Categoria vinculada a " + vinculadas + " receita(s). Remoção não permitida.");
            }

            Categoria objetoPersistente = entityManager.find(Categoria.class, objeto.getId());
            if (objetoPersistente != null) {
                entityManager.remove(objetoPersistente);
            }
            entityManager.getTransaction().commit();
        } catch (PersistenceException e) {
            e.printStackTrace();
            try {
                if (entityManager.getTransaction().isActive()) entityManager.getTransaction().rollback();
            } catch (Exception ex) {
                // ignore
            }
            throw e;
        } finally {
            entityManager.close();
        }
    }

    @Override
    public Categoria buscar(Long id) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            return entityManager.find(Categoria.class, id);
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
        return null;
    }

    @Override
    public List<Categoria> buscarTodos() {
        EntityManager entityManager = factory.createEntityManager();
        try {
            Query q = entityManager.createQuery("select c from Categoria c");
            return q.getResultList();
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
        return null;
    }

   
    public List<Categoria> buscarPorNome(String termo) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            if (termo == null || termo.trim().isEmpty()) {
                return java.util.Collections.emptyList();
            }
            Query q = entityManager.createQuery("select c from Categoria c where lower(c.nome) like :term");
            q.setParameter("term", "%" + termo.toLowerCase() + "%");
            return q.getResultList();
        } catch (PersistenceException e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        } finally {
            entityManager.close();
        }
    }


    public Optional<Categoria> buscarPorNomeExato(String nome) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            Query q = entityManager.createQuery("select c from Categoria c where upper(c.nome) = upper(:nomeParam)");
            q.setParameter("nomeParam", nome);
            List<Categoria> resultados = q.getResultList();
            return resultados.stream().findFirst();
        } catch (PersistenceException e) {
            e.printStackTrace();
            return Optional.empty();
        } finally {
            entityManager.close();
        }
    }

}