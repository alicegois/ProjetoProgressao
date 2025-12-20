package window;

import persistence.ReceitaDAO;
import model.Receita;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

// TelaBuscarReceitaNome: painel para pesquisar receitas por nome ou termo.
// - Solicita um termo de busca e usa ReceitaDAO.buscarPorNome(termo)
// - Mostra os resultados em uma tabela (ID, Nome, Categoria, Favorita)
// - Possui botão de voltar para retornar à tela anterior
public class TelaBuscarReceitaNome extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtNome;
    private JTable tableResultados;
    private DefaultTableModel model;

	public TelaBuscarReceitaNome(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("BUSCAR RECEITA POR NOME", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Painel de Busca
        JPanel pnlBusca = new JPanel(new FlowLayout());
        pnlBusca.add(new JLabel("Nome/Palavra-chave:"));
        txtNome = new JTextField(20);
        pnlBusca.add(txtNome);
        JButton btnBuscar = new JButton("BUSCAR");
        pnlBusca.add(btnBuscar);
        add(pnlBusca, BorderLayout.NORTH);

        // Tabela de Resultados
        String[] colunas = {"ID", "Nome da Receita", "Categoria", "Favorita"};
        model = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        }; 
        tableResultados = new JTable(model);
        JScrollPane scrollTable = new JScrollPane(tableResultados);
        add(scrollTable, BorderLayout.CENTER);

        // Painel de Botões
        JPanel pnlBotoes = new JPanel();
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);
        
        // --- LÓGICA FUNCIONAL ---
        btnBuscar.addActionListener(e -> buscarReceitasPorNome());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    // Realiza a busca por termo e preenche a tabela de resultados
    private void buscarReceitasPorNome() {
        String termo = txtNome.getText().trim();
        model.setRowCount(0); 

        if (termo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite um termo para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            ReceitaDAO dao = new ReceitaDAO();
            // Utiliza o helper buscarPorNome do ReceitaDAO
            List<Receita> receitas = dao.buscarPorNome(termo); 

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
                model.addRow(new Object[]{"N/A", "Nenhuma receita encontrada com o termo: " + termo, "", ""});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar receitas: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}