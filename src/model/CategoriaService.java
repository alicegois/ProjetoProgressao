package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import persistence.CategoriaDAO;

//essa classe gerencia todas as operações relacionadas às categorias de receitas
public class CategoriaService {

    private CategoriaDAO categoriaDAO;

    public CategoriaService() {
        this.categoriaDAO = new CategoriaDAO();
    }

    //responsavel por adicionar uma nova categoria
    public Categoria adicionarCategoria(String nome) {
        if (nomeExiste(nome)) {
            return null;
        }
        Categoria novaCategoria = new Categoria(nome);
        categoriaDAO.criar(novaCategoria);
        return novaCategoria;
    }

    public List<Categoria> listarCategorias() {
        List<Categoria> lista = categoriaDAO.buscarTodos();
        return lista != null ? lista : new ArrayList<>();
    }

    //buscando a categoria pelo seu id
    public Optional<Categoria> buscarCategoriaPorId(long id) {
        Categoria c = categoriaDAO.buscar(id);
        return Optional.ofNullable(c);
    }

    //removendo uma categoria pelo seu id
    public boolean removerCategoria(long id) {
        Categoria c = categoriaDAO.buscar(id);
        if (c != null) {
            categoriaDAO.remover(c);
            return true;
        }
        return false;
    }

    //verificando se já existe uma categoria com o nome fornecido
    public boolean nomeExiste(String nome) {
        if (nome == null) return false;
        return categoriaDAO.buscarPorNomeExato(nome).isPresent();
    }
}