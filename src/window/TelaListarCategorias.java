package window;

import persistence.CategoriaDAO;
import model.Categoria; // Assumindo a existência da classe model.Categoria

import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class TelaListarCategorias extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTable tableCategorias;
    private DefaultTableModel model; // Tornar o modelo acessível para o método de carregamento

	public TelaListarCategorias(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());

        // Título
        JLabel lblTitulo = new JLabel("LISTA DE CATEGORIAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Tabela (JTable)
        String[] colunas = {"ID", "Nome da Categoria", "Descrição"};
        model = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Torna as células não editáveis
            }
        }; 
        tableCategorias = new JTable(model);
        JScrollPane scrollTable = new JScrollPane(tableCategorias);
        add(scrollTable, BorderLayout.CENTER);

        // Painel de Botões
        JPanel pnlBotoes = new JPanel();
        JButton btnAtualizar = new JButton("ATUALIZAR LISTA");
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnAtualizar);
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);
        
        // --- LÓGICA FUNCIONAL ---

        // Carrega a lista ao iniciar a tela
        carregarListaCategorias();
        
        // 1. Ação Atualizar
        btnAtualizar.addActionListener(e -> carregarListaCategorias());
        
        // 2. Ação Voltar
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    /**
     * Busca todas as categorias no banco e preenche a tabela.
     */
    private void carregarListaCategorias() {
        try {
            CategoriaDAO dao = new CategoriaDAO();
            List<Categoria> categorias = dao.buscarTodos();

            // Limpa o modelo da tabela
            model.setRowCount(0); 

            if (categorias != null && !categorias.isEmpty()) {
                for (Categoria c : categorias) {
                    model.addRow(new Object[]{
                        c.getId(),
                        c.getNome(),
                        c.getDescricao() != null ? c.getDescricao() : ""
                    });
                }
            } else {
                model.addRow(new Object[]{"N/A", "Nenhuma categoria cadastrada.", ""});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar lista: " + e.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }
}