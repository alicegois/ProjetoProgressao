package window;

import persistence.ReceitaDAO;
import model.Receita;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

// TelaListarReceita: JPanel que exibe todas as receitas em uma tabela.
// - Consulta o banco usando ReceitaDAO.buscarTodos()
// - Preenche um DefaultTableModel com colunas ID, Nome, Categoria e Favorita
// - Permite atualizar a lista e retornar à tela anterior
public class TelaListarReceita extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTable tableReceitas;
    private DefaultTableModel model;

	public TelaListarReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("LISTA DE TODAS AS RECEITAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        String[] colunas = {"ID", "Nome da Receita", "Categoria", "Favorita"};
        model = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        }; 
        tableReceitas = new JTable(model);
        JScrollPane scrollTable = new JScrollPane(tableReceitas);
        add(scrollTable, BorderLayout.CENTER);

        JPanel pnlBotoes = new JPanel();
        JButton btnAtualizar = new JButton("ATUALIZAR LISTA");
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnAtualizar);
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);
        
        // --- LÓGICA FUNCIONAL ---
        carregarListaReceitas();
        btnAtualizar.addActionListener(e -> carregarListaReceitas());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    // Carrega todas as receitas do banco e atualiza o modelo da tabela
    private void carregarListaReceitas() {
        try {
            ReceitaDAO dao = new ReceitaDAO();
            List<Receita> receitas = dao.buscarTodos();

            model.setRowCount(0); 

            if (receitas != null && !receitas.isEmpty()) {
                for (Receita r : receitas) {
                    model.addRow(new Object[]{
                        r.getId(),
                        r.getNome(),
                        r.getCategoria() != null ? r.getCategoria().getNome() : "N/A",
                        r.isFavorita() ? "Sim ❤️" : "Não"
                    });
                }
            } else {
                model.addRow(new Object[]{"N/A", "Nenhuma receita cadastrada.", "", ""});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar lista de receitas: " + e.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }
}