package model;

import java.util.Optional;

import persistence.UsuarioDAO;

public class UsuarioService {

    // Adicionar o DAO para persistência no banco
    private UsuarioDAO usuarioDAO;

    private Usuario usuarioLogado;

    //esse construtor vai ser chamado sempre que uma nova instância de UsuarioService for criada
    public UsuarioService() {
        // Inicializar o DAO
        this.usuarioDAO = new UsuarioDAO();
    }

    //cadastrando um novo email no sistema
    public boolean cadastrarUsuario(String nome, String email, String senha) {
        if (emailExiste(email)) {
            System.out.println("Erro: Já existe um usuário com o email '" + email + "'.");
            return false;
        }

        Usuario novoUsuario = new Usuario(nome, email, senha);
        
        try {
            // USAR O DAO para salvar no banco de dados
            usuarioDAO.criar(novoUsuario);
            return true;
        } catch (Exception e) {
            // Em caso de erro de persistência
            e.printStackTrace();
            return false;
        }
    }

    // Autenticação: busca usuário por email e compara senha
    public Optional<Usuario> autenticarUsuario(String email, String senha) {
        // Usar o método de busca por email do DAO
        Optional<Usuario> usuarioOpt = usuarioDAO.buscarPorEmail(email);

        if (usuarioOpt.isPresent() && usuarioOpt.get().getSenha().equals(senha)) {
            usuarioLogado = usuarioOpt.get();
            return usuarioOpt;
        }
        
        usuarioLogado = null;
        return Optional.empty();
    }

    //verificando se o e-mail já existe
    public boolean emailExiste(String email) {
        if (email == null) return false;
        // Usar o método de busca por email do DAO
        return usuarioDAO.buscarPorEmail(email).isPresent();
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }
}