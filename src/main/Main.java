package main;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import model.Categoria;
import model.CategoriaService;
import model.EmailSender;
import model.Receita;
import model.ReceitaService;
import model.Usuario;
import model.UsuarioService;

// Main (console) - interface de terminal do aplicativo Portfólio de Receitas.
// - Fornece menus para cadastro/autenticação de usuário, categorias, receitas e favoritos.
// - Delega operações de negócio para as classes de serviço (UsuarioService, CategoriaService, ReceitaService).
public class Main {

    private static Scanner scanner = new Scanner(System.in);

    // Instâncias do serviço usadas para realizar operações (persistência via DAOs internos aos serviços)
    private static UsuarioService usuarioService = new UsuarioService();
    private static CategoriaService categoriaService = new CategoriaService();
    private static ReceitaService receitaService = new ReceitaService();
    private static Usuario usuarioLogado = null; // usuário atualmente autenticado; null quando ninguém está logado

    // Ponto de entrada da aplicação (console)
    public static void main(String[] args) {
        System.out.println("bem-vindo ao Portfólio de Receitas!");

        int opcaoInicial;
        do {
            exibirMenuInicial(); // exibe o menu inicial
            opcaoInicial = obterEscolhaUsuario(); // lê a seleção do usuário

            switch (opcaoInicial) {
                case 1:
                    cadastrarUsuario(); // fluxo de cadastro
                    break;
                case 2:
                    autenticarUsuario(); // fluxo de login
                    break;
                case 3:
                    if (usuarioLogado != null) {
                        exibirMenuPrincipal(); // se já estiver logado, entra no menu principal
                    } else {
                        System.out.println("Por favor, faça login primeiro.");
                    }
                    break;
                case 0:
                    System.out.println("Saindo... Obrigada por usar o Portfólio de Receitas!");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcaoInicial != 0);

        scanner.close();
    }

    // --- MÉTODOS DE EXIBIÇÃO ---

    // Exibe as opções do menu inicial (cadastrar, login, visualização)
    private static void exibirMenuInicial() {
        System.out.println("\n--- Menu Inicial ---");
        System.out.println("1. Cadastrar");
        System.out.println("2. Login");
        System.out.println("0. Sair");
        System.out.print("Escolha uma opção: ");
    }

    // Exibe o menu principal após o usuário ser autenticado
    private static void exibirMenuPrincipal() {
        int opcaoPrincipal;
        do {
            System.out.println("\n--- Menu Principal ---");
            System.out.println("1. Categorias");
            System.out.println("2. Receitas");
            System.out.println("3. Favoritos");
            System.out.println("0. Logout");
            System.out.print("Escolha uma opção: ");
            opcaoPrincipal = obterEscolhaUsuario();

            switch (opcaoPrincipal) {
                case 1:
                    menuCategorias();
                    break;
                case 2:
                    menuReceitas();
                    break;
                case 3:
                    menuFavoritos();
                    break;
                case 0:
                    System.out.println("Logout realizado. Retornando ao menu inicial.");
                    usuarioLogado = null; // garante o logout
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcaoPrincipal != 0);
    }
    // Lê com segurança a escolha inteira do usuário; retorna -1 em caso de erro de conversão
    private static int obterEscolhaUsuario() {
        try {
            // Lê a linha completa
            String line = scanner.nextLine();
            // Tenta converter para inteiro. Se falhar, retorna -1 (opção inválida).
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return -1; // Opção inválida
        }
    }
    private static String obterTextoUsuario(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    // Exibe uma receita de forma legível no console, se não for nula
    private static void exibirReceita(Receita receita) {
	    if (receita != null) {
	        System.out.println("---------------------------------");
	        System.out.println(receita.toString());
	        System.out.println("---------------------------------");
	    }
	}
    // Realiza o cadastro do usuário. Delegar para UsuarioService que persiste via DAO.
    private static void cadastrarUsuario() {
        System.out.println("\n--- Cadastro de Usuário ---");
        String nome = obterTextoUsuario("Nome: ");
        String email = obterTextoUsuario("Email: ");
        String senha = obterTextoUsuario("Senha: ");

        if (usuarioService.cadastrarUsuario(nome, email, senha)) {
           /* mensagem de sucesso comentada intencionalmente no código original */
        } 
    }

    // Realiza o login: solicita email+senha e pede ao UsuarioService para autenticar
    private static void autenticarUsuario() {
        System.out.println("\n--- Login ---");
        String email = obterTextoUsuario("Email: ");
        String senha = obterTextoUsuario("Senha: ");

        Optional<Usuario> usuarioOpt = usuarioService.autenticarUsuario(email, senha);

        if (usuarioOpt.isPresent()) {
            usuarioLogado = usuarioOpt.get();
            System.out.println("Bem-vindo(a), " + usuarioLogado.getNome() + "! Login realizado com sucesso.");
            exibirMenuPrincipal();
        } else {
            System.out.println("Falha no login. Email ou senha inválidos.");
            usuarioLogado = null;
        }
    }
    private static void menuCategorias() {
        int opcaoCat;
        do {
            System.out.println("\n--- Menu Categorias ---");
            System.out.println("1. Adicionar Categoria");
            System.out.println("2. Listar Categorias");
            System.out.println("3. Excluir Categoria");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");
            opcaoCat = obterEscolhaUsuario();

            switch (opcaoCat) {
                case 1:
                    adicionarCategoria();
                    break;
                case 2:
                    listarCategorias();
                    break;
                case 3:
                    excluirCategoria();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcaoCat != 0);
    }

    private static void adicionarCategoria() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. Apenas usuários logados podem adicionar categorias.");
            return;
        }

        System.out.println("\n--- Adicionar Categoria ---");
        String nome = obterTextoUsuario("Nome da nova categoria: ");

        Categoria novaCat = categoriaService.adicionarCategoria(nome);
        if (novaCat != null) {
            System.out.println("Categoria '" + novaCat.getNome() + "' adicionada com ID: " + novaCat.getId());
        } else {
            System.out.println("Falha ao adicionar categoria. (Nome já existe ou erro no banco)");
        }
    }

    private static void listarCategorias() {
        System.out.println("\n--- Lista de Categorias ---");
        List<Categoria> categorias = categoriaService.listarCategorias();
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
            return;
        }
        categorias.forEach(System.out::println);
    }

    private static void excluirCategoria() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. Apenas usuários logados podem excluir categorias.");
            return;
        }

        listarCategorias();
        System.out.println("\n--- Excluir Categoria ---");
        System.out.print("ID da categoria a ser excluída: ");
        int id = obterEscolhaUsuario();

        // Evita excluir categoria que tenha receitas associadas
        long lid = id;
        boolean hasAssociated = receitaService.listarReceitas().stream()
                .anyMatch(r -> r.getCategoria() != null && r.getCategoria().getId() != null && r.getCategoria().getId().longValue() == lid);
        if (hasAssociated) {
            System.out.println("Falha ao remover categoria: existem receitas associadas a esta categoria. Remova ou recategorize as receitas primeiro.");
            return;
        }

        if (categoriaService.removerCategoria(id)) {
            System.out.println("Categoria removida com sucesso.");
        } else {
            System.out.println("Falha ao remover categoria. Verifique se o ID existe.");
        }
    }
    private static void menuReceitas() {
        int opcaoReceita;
        do {
            System.out.println("\n--- Menu Receitas ---");
            System.out.println("1. Adicionar Receita");
            System.out.println("2. Listar Todas as Receitas");
            System.out.println("3. Buscar Receita por ID");
            System.out.println("4. Pesquisar Receita por Nome");
            System.out.println("5. Marcar/Desmarcar como Favorita");
            System.out.println("6. Atualizar Receita");
            System.out.println("7. Excluir Receita");
            System.out.println("8. Exportar Receita por Email (Requer Login)");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");
            opcaoReceita = obterEscolhaUsuario();

            switch (opcaoReceita) {
                case 1:
                    adicionarReceita();
                    break;
                case 2:
                    listarTodasReceitas();
                    break;
                case 3:
                    buscarReceitaPorId();
                    break;
                case 4:
                    pesquisarReceitaPorNome();
                    break;
                case 5:
                    marcarComoFavorita();
                    break;
                case 6:
                    atualizarReceita();
                    break;
                case 7:
                    excluirReceita();
                    break;
                case 8:
                    menuExportarReceita();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcaoReceita != 0);
    }

    private static void adicionarReceita() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. Apenas usuários logados podem adicionar receitas.");
            return;
        }

        // Garante que exista pelo menos uma categoria cadastrada
        List<Categoria> categorias = categoriaService.listarCategorias();
        if (categorias.isEmpty()) {
            System.out.println("Não há categorias cadastradas. Cadastre uma categoria antes de adicionar receitas.");
            return;
        }

        System.out.println("\n--- Adicionar Receita ---");
        String nome = obterTextoUsuario("Nome da receita: ");
        String ingredientes = obterTextoUsuario("Ingredientes: ");
        String modoPreparo = obterTextoUsuario("Modo de Preparo: ");

        // Exige que o usuário selecione uma categoria válida (ou cancele)
        listarCategorias();
        Categoria categoria = null;
        while (true) {
            System.out.print("ID da categoria (obrigatório) ou 0 para cancelar: ");
            int catId = obterEscolhaUsuario();
            if (catId == 0) {
                System.out.println("Operação cancelada. Receita não cadastrada.");
                return;
            }
            categoria = categoriaService.buscarCategoriaPorId(catId).orElse(null);
            if (categoria == null) {
                System.out.println("ID de categoria inválido. Tente novamente ou digite 0 para cancelar.");
                continue;
            }
            break;
        }

        Receita novaReceita = receitaService.adicionarReceita(nome, ingredientes, modoPreparo, categoria);
        if (novaReceita != null) {
            System.out.println("Receita '" + novaReceita.getNome() + "' adicionada com ID: " + novaReceita.getId());
        } else {
            System.out.println("Falha ao adicionar receita. (Nome já existe ou erro no banco)");
        }
    }

    private static void listarTodasReceitas() {
        System.out.println("\n--- Lista de Todas as Receitas ---");
        List<Receita> receitas = receitaService.listarReceitas();
        if (receitas.isEmpty()) {
            System.out.println("Nenhuma receita cadastrada.");
            return;
        }
        receitas.forEach(Main::exibirReceita);
    }

    private static void buscarReceitaPorId() {
        System.out.println("\n--- Buscar Receita por ID ---");
        System.out.print("ID da receita: ");
        int id = obterEscolhaUsuario();

        Optional<Receita> receitaOpt = receitaService.buscarReceitaPorId(id);
        if (receitaOpt.isPresent()) {
            exibirReceita(receitaOpt.get());
        } else {
            System.out.println("Receita com ID " + id + " não encontrada.");
        }
    }

    private static void pesquisarReceitaPorNome() {
        System.out.println("\n--- Pesquisar Receita por Nome ---");
        String termo = obterTextoUsuario("Digite o termo de pesquisa: ");

        List<Receita> resultados = receitaService.pesquisarReceitaPorNome(termo);

        if (resultados.isEmpty()) {
            System.out.println("Nenhuma receita encontrada para o termo: " + termo);
            return;
        }

        System.out.println("\n--- Resultados da Pesquisa ---");
        resultados.forEach(Main::exibirReceita);
    }

    private static void marcarComoFavorita() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. Apenas usuários logados podem marcar favoritos.");
            return;
        }

        listarTodasReceitas();
        System.out.println("\n--- Marcar/Desmarcar Favorita ---");
        System.out.print("ID da receita: ");
        int id = obterEscolhaUsuario();

        System.out.print("Marcar como favorita? (1 - Sim / 0 - Não): ");
        int op = obterEscolhaUsuario();
        boolean favorita = op == 1;

        if (receitaService.marcarReceitaComoFavorita(id, favorita)) {
            System.out.println("Receita com ID " + id + " marcada como " + (favorita ? "favorita." : "não favorita."));
        } else {
            System.out.println("Falha ao atualizar favorito. ID não encontrado.");
        }
    }

    private static void atualizarReceita() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. Apenas usuários logados podem atualizar receitas.");
            return;
        }

        listarTodasReceitas();
        System.out.println("\n--- Atualizar Receita ---");
        System.out.print("ID da receita a ser atualizada: ");
        int id = obterEscolhaUsuario();

        Optional<Receita> receitaOpt = receitaService.buscarReceitaPorId(id);
        if (!receitaOpt.isPresent()) {
            System.out.println("Receita com ID " + id + " não encontrada.");
            return;
        }

        Receita receita = receitaOpt.get();
        System.out.println("\nDados atuais: " + receita.getNome());
        String novoNome = obterTextoUsuario("Novo Nome (deixe vazio para manter): ");
        String novosIngr = obterTextoUsuario("Novos Ingredientes (deixe vazio para manter): ");
        String novoModo = obterTextoUsuario("Novo Modo de Preparo (deixe vazio para manter): ");

        // Seleção de categoria: 0 para manter atual, caso contrário deve ser uma categoria cadastrada
        listarCategorias();
        System.out.println("Categoria atual: " + (receita.getCategoria() != null ? receita.getCategoria().getNome() : "Nenhuma"));
        System.out.print("ID da nova categoria (0 para manter atual): ");
        int catId = obterEscolhaUsuario();

        Categoria novaCat = null;
        if (catId == 0) {
            novaCat = receita.getCategoria();
        } else {
            novaCat = categoriaService.buscarCategoriaPorId(catId).orElse(null);
            if (novaCat == null) {
                System.out.println("ID de categoria inválido. Categoria não será alterada.");
                novaCat = receita.getCategoria();
            }
        }

        boolean ok = receitaService.atualizarReceita(id,
                novoNome.isEmpty() ? null : novoNome,
                novosIngr.isEmpty() ? null : novosIngr,
                novoModo.isEmpty() ? null : novoModo,
                novaCat);

        if (ok) {
            System.out.println("Receita atualizada com sucesso.");
        } else {
            System.out.println("Falha ao atualizar receita. (Nome duplicado ou erro no banco)");
        }
    }

    private static void excluirReceita() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. Apenas usuários logados podem excluir receitas.");
            return;
        }

        listarTodasReceitas();
        System.out.println("\n--- Excluir Receita ---");
        System.out.print("ID da receita: ");
        int id = obterEscolhaUsuario();
        if (receitaService.removerReceita(id)) {
            System.out.println("Receita removida com sucesso.");
        } else {
            System.out.println("Falha ao remover receita (ID não encontrado).");
        }
    }
    private static void menuFavoritos() {
        int opcaoFav;
        do {
            System.out.println("\n--- Menu Favoritos ---");
            System.out.println("1. Listar Favoritas");
            System.out.println("2. Marcar/Desmarcar (Volta para o Menu Receitas)");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opção: ");
            opcaoFav = obterEscolhaUsuario();

            switch (opcaoFav) {
                case 1:
                    listarReceitasFavoritas();
                    break;
                case 2:
                    marcarComoFavorita(); // Chama o método do menu receitas
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcaoFav != 0);
    }

    private static void listarReceitasFavoritas() {
        System.out.println("\n--- Lista de Receitas Favoritas ---");
        List<Receita> favoritas = receitaService.listarReceitasFavoritas();
        if (favoritas.isEmpty()) {
            System.out.println("Nenhuma receita marcada como favorita.");
            return;
        }
        favoritas.forEach(Main::exibirReceita);
    }
    private static void menuExportarReceita() {
        if (usuarioLogado == null) {
            System.out.println("Acesso negado. É necessário estar logado para exportar por email.");
            return;
        }

        listarTodasReceitas();
        System.out.println("\n--- Exportar Receita por Email ---");
        System.out.print("ID da receita a exportar: ");
        int id = obterEscolhaUsuario();

        Optional<Receita> receitaOpt = receitaService.buscarReceitaPorId(id);
        if (!receitaOpt.isPresent()) {
            System.out.println("Receita com ID " + id + " não encontrada.");
            return;
        }

        Receita receita = receitaOpt.get();
        System.out.print("Email do destinatário (deixe vazio para enviar para você): ");
        String destinatario = scanner.nextLine();
        if (destinatario.trim().isEmpty()) {
            destinatario = usuarioLogado.getEmail();
        }

        exportarReceitaPorEmail(receita, destinatario);
    }

    // Monta um corpo HTML simples e chama EmailSender.sendEmail
    private static void exportarReceitaPorEmail(Receita receita, String destinatario) {
        String assunto = "[Portfólio de Receitas] Sua Receita: " + receita.getNome();

        // Converte o formato da receita para HTML simples para o corpo do email
        String corpoHtml = "<html><body style='font-family: sans-serif;'>"
                + "<h2>" + receita.getNome() + "</h2>"
                + "<p><strong>Categoria:</strong> " + (receita.getCategoria() != null ? receita.getCategoria().getNome() : "Nenhuma") + "</p>"
                + "<h3>Ingredientes:</h3>"
                + "<pre>" + receita.getIngredientes() + "</pre>"
                + "<h3>Modo de Preparo:</h3>"
                + "<pre>" + receita.getModoPreparo() + "</pre>"
                + "<p><i>Esta receita foi exportada do Portfólio de Receitas.</i></p>"
                + "</body></html>";

        if (EmailSender.sendEmail(destinatario, assunto, corpoHtml)) {
            System.out.println("Receita '" + receita.getNome() + "' exportada com sucesso para: " + destinatario);
        } else {
            System.out.println("Falha ao exportar receita por email. Verifique a configuração do seu EMAIL_SENDER e EMAIL_APP_PASSWORD.");
        }
    }
}