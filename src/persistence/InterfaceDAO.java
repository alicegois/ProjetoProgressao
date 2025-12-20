package persistence;

import java.util.List;

// Generic DAO interface that defines basic CRUD operations used by all DAOs in the project.
// Implementations (e.g., CategoriaDAO, ReceitaDAO, UsuarioDAO) should use a JPA EntityManager
// obtained from PersistenceFactory to perform database operations.
public interface InterfaceDAO<O> {

    // Persist a new entity instance
    public void criar(O objeto);

    // Merge/Update an existing entity
    public void atualizar(O objeto);

    // Remove an entity (the implementation should first attach/find the persistent instance)
    public void remover(O objeto);

    // Find an entity by primary key
    public O buscar(Long id);

    // Return all instances of the entity type
    public List<O> buscarTodos();

}