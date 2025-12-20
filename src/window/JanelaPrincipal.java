package window;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// JanelaPrincipal: frame principal da aplicação com barra de menus.
// - Contém o painel "panelContainer" onde diferentes telas (JPanel) são trocadas
// - Cria menus para Usuário, Categorias, Receitas e Sobre
// - Cada item de menu chama trocarTela(...) para exibir a tela correspondente
public class JanelaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private final JPanel panelContainer; // container que recebe as telas
    // Variável que será usada para referenciar o menu "Usuário" no método trocarTela
    private final JMenu JMenuUsuario; 

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					JanelaPrincipal frame = new JanelaPrincipal();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public JanelaPrincipal() {
		//Configurações da Janela Principal
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setTitle("App Portfolio Receitas");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1326, 767);
		
		//Configuração da Barra de Menu
		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);
		
		// Configuração do Content Pane (Container Base) 
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(0, 0)); 
		setContentPane(contentPane);
		
		//Painel Container: Onde as telas serão trocadas
		panelContainer = new JPanel(); 
		panelContainer.setLayout(new BorderLayout(0, 0)); 
		contentPane.add(panelContainer, BorderLayout.CENTER);
		
		//MENU: Usuário
		JMenuUsuario = new JMenu("Usuário");
		JMenuUsuario.setMnemonic('U');
		menuBar.add(JMenuUsuario);
		
		JMenuItem MenuItemCadastrar = new JMenuItem("Cadastrar");
		// Ao clicar, abre a tela de cadastro de usuário dentro do painel central
		MenuItemCadastrar.addActionListener(e -> trocarTela(new TelaCadastroUsuario(JanelaPrincipal.this)));
		JMenuUsuario.add(MenuItemCadastrar);
		
		JMenuItem MenuItemLogin = new JMenuItem("Login");
		// Ao clicar, abre a tela de login
		MenuItemLogin.addActionListener(e -> trocarTela(new TelaLogin(JanelaPrincipal.this)));
		JMenuUsuario.add(MenuItemLogin);
		
		JMenuItem MenuItemSair = new JMenuItem("Sair");
		// Sai da aplicação
		MenuItemSair.addActionListener(e -> System.exit(0));
		JMenuUsuario.add(MenuItemSair);
		
		// MENU: Categorias
		JMenu JMenuCategorias = new JMenu("Categorias");
		JMenuCategorias.setMnemonic('C');
		menuBar.add(JMenuCategorias);
		
		JMenuItem MenuItemAdicionar = new JMenuItem("Adicionar Categoria");
		// Abre a tela para adicionar categoria
		MenuItemAdicionar.addActionListener(e -> trocarTela(new TelaAdicionarCategoria(JanelaPrincipal.this)));
		JMenuCategorias.add(MenuItemAdicionar);
		
		JMenuItem MenuItemListar = new JMenuItem("Listar Categorias");
		// Abre a tela de listagem de categorias
		MenuItemListar.addActionListener(e -> trocarTela(new TelaListarCategorias(JanelaPrincipal.this)));
		JMenuCategorias.add(MenuItemListar);
		
		JMenuItem MenuItemExcluir = new JMenuItem("Excluir Categoria");
		// Abre a tela para exclusão de categorias
		MenuItemExcluir.addActionListener(e -> trocarTela(new TelaExcluirCategoria(JanelaPrincipal.this)));
		JMenuCategorias.add(MenuItemExcluir);
		
		JMenuItem MenuItemVoltarCategoria = new JMenuItem("Voltar");
		// Volta para um painel limpo (padrão)
		MenuItemVoltarCategoria.addActionListener(e -> trocarTela(new JPanel())); // Volta para um painel limpo
		JMenuCategorias.add(MenuItemVoltarCategoria);
		
		// MENU: Receitas
		JMenu JMenuReceitas = new JMenu("Receitas");
		JMenuReceitas.setMnemonic('R');
		menuBar.add(JMenuReceitas);
		
		JMenuItem MenuItemAdicionarReceita = new JMenuItem("Adicionar Receita");
		MenuItemAdicionarReceita.addActionListener(e -> trocarTela(new TelaAdicionarReceita(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemAdicionarReceita);
		
		JMenuItem MenuItemListarReceita = new JMenuItem("Listar Receitas");
		MenuItemListarReceita.addActionListener(e -> trocarTela(new TelaListarReceita(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemListarReceita);
		
		JMenuItem MenuItemBuscarID = new JMenuItem("Buscar Receita por ID");
		MenuItemBuscarID.addActionListener(e -> trocarTela(new TelaBuscarReceitaID(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemBuscarID);
		
		JMenuItem MenuItemBuscarNome = new JMenuItem("Buscar Receita por Nome");
		MenuItemBuscarNome.addActionListener(e -> trocarTela(new TelaBuscarReceitaNome(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemBuscarNome);
		
		JMenuItem MenuItemFavoritarReceita = new JMenuItem("Marcar/Desmarcar Receita como Favorita");
		MenuItemFavoritarReceita.addActionListener(e -> trocarTela(new TelaFavoritarReceita(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemFavoritarReceita);
		
		JMenuItem MenuItemAtualizarReceita = new JMenuItem("Atualizar Receita");
		MenuItemAtualizarReceita.addActionListener(e -> trocarTela(new TelaAtualizarReceita(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemAtualizarReceita);
		
		JMenuItem MenuItemExcluirReceita = new JMenuItem("Excluir Receita");
		MenuItemExcluirReceita.addActionListener(e -> trocarTela(new TelaExcluirReceita(JanelaPrincipal.this)));
		JMenuReceitas.add(MenuItemExcluirReceita);
		
		JMenuItem MenuItemVoltarReceita = new JMenuItem("Voltar ");
		MenuItemVoltarReceita.addActionListener(e -> trocarTela(new JPanel())); // Volta para um painel limpo
		JMenuReceitas.add(MenuItemVoltarReceita);
		
		// MENU: Sobre
		JMenu MenuSobre = new JMenu("Sobre");
		MenuSobre.setMnemonic('S');
		menuBar.add(MenuSobre);
		
		JMenuItem MenuItemSobre = new JMenuItem("Desenvolvido por Maria Alice de Góis Neves - alice.gois@academico.ifpb.edu.br");
		MenuSobre.add(MenuItemSobre);
		
		// Inicia com uma tela limpa
		trocarTela(new JPanel()); 
	}
	
	/**
	 * Remove a tela atual do container e adiciona a nova tela (JPanel).
	 * @param novaTela O JPanel que representa a nova tela a ser exibida.
	 */
	public void trocarTela(JPanel novaTela) {
	    // 1. Remove todos os componentes do container
	    panelContainer.removeAll();
	    
	    // 2. Adiciona o novo JPanel (a nova tela) no centro
	    panelContainer.add(novaTela, BorderLayout.CENTER);
	    
	    // 3. Informa ao Swing que o layout mudou e precisa ser redesenhado
	    panelContainer.revalidate();
	    panelContainer.repaint();
	}
}