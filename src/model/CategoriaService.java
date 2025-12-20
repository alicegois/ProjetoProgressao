package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import persistence.CategoriaDAO;

// Camada de serviço para Categoria - contém lógica de negócio e validações
// - Usa CategoriaDAO para realizar operações de persistência
// - Garante nomes de categoria únicos através de nomeExiste
public class CategoriaService {

    private CategoriaDAO categoriaDAO;

    public CategoriaService() {
        this.categoriaDAO = new CategoriaDAO();
    }

    // Responsável por adicionar uma nova categoria após verificar a unicidade
    public Categoria adicionarCategoria(String nome) {
        if (nomeExiste(nome)) {
            return null;
        }
        Categoria novaCategoria = new Categoria(nome);
        categoriaDAO.criar(novaCategoria);
        return novaCategoria;
    }

    // Retorna todas as categorias (nunca null)
    public List<Categoria> listarCategorias() {
        List<Categoria> lista = categoriaDAO.buscarTodos();
        return lista != null ? lista : new ArrayList<>();
    }

    // Encontra uma categoria por id
    public Optional<Categoria> buscarCategoriaPorId(long id) {
        Categoria c = categoriaDAO.buscar(id);
        return Optional.ofNullable(c);
    }

    // Remove uma categoria se ela existir
    public boolean removerCategoria(long id) {
        Categoria c = categoriaDAO.buscar(id);
        if (c != null) {
            categoriaDAO.remover(c);
            return true;
        }
        return false;
    }

    // Verifica se um nome de categoria já existe (case-insensitive)
    public boolean nomeExiste(String nome) {
        if (nome == null) return false;
        return categoriaDAO.buscarPorNomeExato(nome).isPresent();
    }
}