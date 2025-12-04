package persistence;

import java.util.List;

public interface InterfaceDAO<O> {

    public void criar(O objeto);

    public void atualizar(O objeto);

    public void remover(O objeto);

    public O buscar(Long id);

    public List<O> buscarTodos();

}