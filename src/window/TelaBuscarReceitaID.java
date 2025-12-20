package window;

import persistence.ReceitaDAO;
import model.Receita;

import javax.swing.*;
import java.awt.*;

// TelaBuscarReceitaID: painel que permite ao usuário buscar uma receita pelo seu ID
// - Possui campo de texto para inserir o ID e botão BUSCAR
// - Exibe os detalhes da receita em uma área de texto (não editável)
// - Usa ReceitaDAO.buscar(id) para recuperar a receita do banco
public class TelaBuscarReceitaID extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtId;
    private JTextArea txtDetalhes;

	public TelaBuscarReceitaID(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("BUSCAR RECEITA POR ID", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Painel de Busca
        JPanel pnlBusca = new JPanel(new FlowLayout());
        pnlBusca.add(new JLabel("ID da Receita:"));
        txtId = new JTextField(10);
        pnlBusca.add(txtId);
        JButton btnBuscar = new JButton("BUSCAR");
        pnlBusca.add(btnBuscar);
        
        // Área de Detalhes (não editável)
        txtDetalhes = new JTextArea(15, 50);
        txtDetalhes.setEditable(false);
        txtDetalhes.setText("Detalhes da receita serão exibidos aqui.");
        JScrollPane scrollDetalhes = new JScrollPane(txtDetalhes);

        JPanel pnlCentral = new JPanel(new BorderLayout(10, 10));
        pnlCentral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlCentral.add(pnlBusca, BorderLayout.NORTH);
        pnlCentral.add(scrollDetalhes, BorderLayout.CENTER);
        
        add(pnlCentral, BorderLayout.CENTER);

        // Botões
        JPanel pnlBotoes = new JPanel();
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);
        
        btnBuscar.addActionListener(e -> buscarReceita());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    // Busca a receita pelo ID informado e exibe os detalhes no campo de texto
    private void buscarReceita() {
        try {
            Long id = Long.parseLong(txtId.getText());
            ReceitaDAO dao = new ReceitaDAO();
            Receita receita = dao.buscar(id);

            if (receita != null) {
                String detalhes = formatarDetalhesReceita(receita);
                txtDetalhes.setText(detalhes);
                txtDetalhes.setCaretPosition(0); // volta ao topo
            } else {
                txtDetalhes.setText("Receita com ID " + id + " não encontrada.");
            }
        } catch (NumberFormatException ex) {
            txtDetalhes.setText("Por favor, insira um ID válido.");
        } catch (Exception ex) {
            txtDetalhes.setText("Erro ao buscar: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Erro de comunicação com o banco: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Formata os dados da receita para apresentação no campo de texto
    private String formatarDetalhesReceita(Receita r) {
        return "--- DETALHES DA RECEITA ---\n\n" +
               "ID: " + r.getId() + "\n" +
               "Nome: " + r.getNome() + "\n" +
               "Categoria: " + (r.getCategoria() != null ? r.getCategoria().getNome() : "N/A") + "\n" +
               "Favorita: " + (r.isFavorita() ? "Sim" : "Não") + "\n\n" +
               "--- INGREDIENTES ---\n" +
               r.getIngredientes() + "\n\n" +
               "--- MODO DE PREPARO ---\n" +
               r.getModoPreparo();
    }
}