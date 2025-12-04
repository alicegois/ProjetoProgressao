package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import persistence.ReceitaDAO;

//a classe ReceitaService gerencia as operações relacionadas às receitas
public class ReceitaService {

    private ReceitaDAO receitaDAO;

    public ReceitaService() {
        this.receitaDAO = new ReceitaDAO();
    }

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

    //retorna uma lista com todas as receitas cadastradas
    public List<Receita> listarReceitas() {
        List<Receita> lista = receitaDAO.buscarTodos();
        return lista != null ? lista : new ArrayList<>();
    }

    //buscando uma receita pelo seu id
    public Optional<Receita> buscarReceitaPorId(long id) {
        Receita r = receitaDAO.buscar(id);
        return Optional.ofNullable(r);
    }

    //marca/desmarca uma receita como favorita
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

    //lista todas as receitas marcadas como favoritas
    public List<Receita> listarReceitasFavoritas() {
        List<Receita> favoritas = new ArrayList<>();
        for (Receita r : listarReceitas()) {
            if (r.isFavorita()) {
                favoritas.add(r);
            }
        }
        return favoritas;
    }

    //atualizando receita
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

    //removendo receita
    public boolean removerReceita(long id) {
        Optional<Receita> r = buscarReceitaPorId(id);
        if (r.isPresent()) {
            receitaDAO.remover(r.get());
            return true;
        }
        return false;
    }

    //verifica se já existe uma receita com o nome fornecido
    public boolean nomeExiste(String nome) {
        if (nome == null) return false;
        return receitaDAO.buscarPorNomeExato(nome).isPresent();
    }

    //pesquisando receita por nome
    public List<Receita> pesquisarReceitaPorNome(String termo) {
        return receitaDAO.buscarPorNome(termo);
    }
}