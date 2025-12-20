package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import persistence.ReceitaDAO;

// Service layer for Receita. Encapsula regras de negócio e validações antes de delegar ao DAO.
// Responsabilidades principais:
// - Garantir nomes únicos de receitas
// - Fornecer métodos para adicionar, listar, buscar, atualizar, remover e marcar favoritas
// - Manter a persistência através de ReceitaDAO
public class ReceitaService {

    private ReceitaDAO receitaDAO;

    public ReceitaService() {
        this.receitaDAO = new ReceitaDAO();
    }

    // Tenta adicionar uma nova receita. Retorna a receita criada ou null em caso de falha (ex.: nome duplicado).
    public Receita adicionarReceita(String nome, String ingredientes, String modoPreparo, Categoria categoria) {
        if (nomeExiste(nome)) {
            System.out.println("Erro: Já existe uma receita com o nome '" + nome + "'.");
            return null; 
        }

        Receita novaReceita = new Receita(null, nome, ingredientes, modoPreparo, categoria);
        try {
            receitaDAO.criar(novaReceita);
            return novaReceita;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Retorna todas as receitas (encapsula retorno nulo do DAO em lista vazia)
    public List<Receita> listarReceitas() {
        List<Receita> lista = receitaDAO.buscarTodos();
        return lista != null ? lista : new ArrayList<>();
    }

    // Busca uma receita por id
    public Optional<Receita> buscarReceitaPorId(long id) {
        Receita r = receitaDAO.buscar(id);
        return Optional.ofNullable(r);
    }

    // Marca/desmarca uma receita como favorita e persiste a mudança
    public boolean marcarReceitaComoFavorita(long id, boolean favorita) {
        Optional<Receita> receitaOpt = buscarReceitaPorId(id);
        if (receitaOpt.isPresent()) {
            Receita receita = receitaOpt.get();
            receita.setFavorita(favorita);
            receitaDAO.atualizar(receita);
            return true;
        }
        return false;
    }

    // Retorna somente as receitas marcadas como favoritas
    public List<Receita> listarReceitasFavoritas() {
        List<Receita> favoritas = new ArrayList<>();
        for (Receita r : listarReceitas()) {
            if (r.isFavorita()) {
                favoritas.add(r);
            }
        }
        return favoritas;
    }

    // Atualiza campos de uma receita existente. Retorna true se a atualização ocorreu com sucesso.
    public boolean atualizarReceita(long id, String novoNome, String novosIngredientes, String novoModoPreparo, Categoria novaCategoria) {
        Optional<Receita> receitaOpt = buscarReceitaPorId(id);
        if (receitaOpt.isPresent()) {
            Receita receita = receitaOpt.get();

            if (novoNome != null && !novoNome.isEmpty() && !receita.getNome().equalsIgnoreCase(novoNome)) {
                if (nomeExiste(novoNome)) {
                    System.out.println("Erro: Já existe uma receita com o nome '" + novoNome + "'.");
                    return false;
                }
                receita.setNome(novoNome);
            }

            receita.setIngredientes(novosIngredientes != null && !novosIngredientes.isEmpty() ? novosIngredientes : receita.getIngredientes());
            receita.setModoPreparo(novoModoPreparo != null && !novoModoPreparo.isEmpty() ? novoModoPreparo : receita.getModoPreparo());
            if (novaCategoria != null) {
                receita.setCategoria(novaCategoria);
            }

            receitaDAO.atualizar(receita);
            return true;
        }
        return false;
    }

    // Remove uma receita pelo id
    public boolean removerReceita(long id) {
        Optional<Receita> r = buscarReceitaPorId(id);
        if (r.isPresent()) {
            receitaDAO.remover(r.get());
            return true;
        }
        return false;
    }

    // Verifica se já existe receita com nome exatamente igual (case-insensitive)
    public boolean nomeExiste(String nome) {
        if (nome == null) return false;
        return receitaDAO.buscarPorNomeExato(nome).isPresent();
    }

    // Pesquisa receitas cujo nome contenha o termo (case-insensitive)
    public List<Receita> pesquisarReceitaPorNome(String termo) {
        return receitaDAO.buscarPorNome(termo);
    }
}