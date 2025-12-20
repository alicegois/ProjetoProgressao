package persistence;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.Query;
import model.Usuario;

// UsuarioDAO: implementação do padrão DAO para a entidade Usuario.
// Responsabilidades:
// - Gerenciar operações CRUD (criar, atualizar, remover, buscar por id, buscar todos)
// - Fornecer helper buscarPorEmail para localizar usuário pelo email (case-insensitive)
// - Cada método abre/fecha um EntityManager e controla transações quando necessário
public class UsuarioDAO implements InterfaceDAO<Usuario> {

    private static final EntityManagerFactory factory = PersistenceFactory.getPersistenceFactory();

    @Override
    public void criar(Usuario objeto) {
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
    public void atualizar(Usuario objeto) {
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
    public void remover(Usuario objeto) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Usuario objetoPersistente = entityManager.find(Usuario.class, objeto.getId());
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
    public Usuario buscar(Long id) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            return entityManager.find(Usuario.class, id);
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
        return null;
    }

    @Override
    public List<Usuario> buscarTodos() {
        EntityManager entityManager = factory.createEntityManager();
        try {
            Query q = entityManager.createQuery("select u from Usuario u");
            return q.getResultList();
        } catch (PersistenceException e) {
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
        return null;
    }
    
    // Busca um usuário pelo email (case-insensitive). Retorna Optional.empty() se não achar.
    public Optional<Usuario> buscarPorEmail(String email) {
        EntityManager entityManager = factory.createEntityManager();
        try {
            // JPQL para buscar um usuário pelo email (case-insensitive)
            Query q = entityManager.createQuery("select u from Usuario u where upper(u.email) = upper(:emailParam)");
            q.setParameter("emailParam", email);
            
            // O getResultList().stream().findFirst() é uma forma segura de lidar com zero ou um resultado
            List<Usuario> resultados = q.getResultList();
            return resultados.stream().findFirst();
            
        } catch (PersistenceException e) {
            e.printStackTrace();
            return Optional.empty();
        } finally {
            entityManager.close();
        }
    }
    
// ... restante do código (se houver) ...

}