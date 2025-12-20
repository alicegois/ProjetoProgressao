package window;

import persistence.ReceitaDAO;
import model.Receita;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

// TelaFavoritarReceita: painel para marcar e desmarcar uma receita como favorita.
// - Permite buscar uma receita por ID (ReceitaDAO.buscar)
// - Exibe o status atual (favorita ou não) e permite alternar o estado
// - Persiste a alteração chamando ReceitaDAO.atualizar
public class TelaFavoritarReceita extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtId;
    private Receita receitaEncontrada;
    private JLabel lblStatusAtual;
    private JButton btnAlternar;

	public TelaFavoritarReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("MARCAR/DESMARCAR RECEITA COMO FAVORITA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Painel Central (Formulário)
        JPanel pnlForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Linha 1: Busca
        gbc.gridx = 0; gbc.gridy = 0; pnlForm.add(new JLabel("ID da Receita:"));
        txtId = new JTextField(10);
        gbc.gridx = 1; gbc.gridy = 0; pnlForm.add(txtId);
        JButton btnBuscar = new JButton("BUSCAR");
        gbc.gridx = 2; gbc.gridy = 0; pnlForm.add(btnBuscar);

        // Linha 2: Status e Alternar
        JPanel pnlStatus = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        pnlStatus.setBorder(BorderFactory.createTitledBorder("Status Atual"));
        lblStatusAtual = new JLabel("Busque uma receita pelo ID para ver o status.");
        btnAlternar = new JButton("ALTERNAR PARA [STATUS]");
        btnAlternar.setEnabled(false);
        
        pnlStatus.add(lblStatusAtual);
        pnlStatus.add(btnAlternar);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3;
        gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
        pnlForm.add(pnlStatus);

        add(pnlForm, BorderLayout.CENTER);

        // Painel de Botões
        JPanel pnlBotoes = new JPanel();
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);
        
        // --- LÓGICA FUNCIONAL ---
        btnBuscar.addActionListener(e -> buscarReceita());
        btnAlternar.addActionListener(e -> alternarStatus());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
        
        // Atualiza a exibição inicial (mensagens e estado do botão)
        atualizarExibicaoInicial();
	}
    
    // Atualiza a interface conforme o estado atual da variável receitaEncontrada
    private void atualizarExibicaoInicial() {
        if (receitaEncontrada == null) {
            lblStatusAtual.setText("Busque uma receita pelo ID para ver o status.");
            btnAlternar.setText("ALTERNAR PARA [STATUS]");
            btnAlternar.setEnabled(false);
        } else {
            String status = receitaEncontrada.isFavorita() ? "Sim ❤️" : "Não 🤍";
            String proximoStatus = receitaEncontrada.isFavorita() ? "NÃO FAVORITA" : "FAVORITA";
            // Mostra o nome e status atual para o usuário
            lblStatusAtual.setText("Receita: " + receitaEncontrada.getNome() + " - FAVORITA: " + status);
            btnAlternar.setText("ALTERNAR PARA: " + proximoStatus);
            btnAlternar.setEnabled(true);
        }
    }
    
    // Busca a receita informada pelo ID e atualiza o painel com as informações
    private void buscarReceita() {
        receitaEncontrada = null;
        try {
            Long id = Long.parseLong(txtId.getText());
            receitaEncontrada = new ReceitaDAO().buscar(id);

            if (receitaEncontrada == null) {
                JOptionPane.showMessageDialog(this, "Receita com ID " + id + " não encontrada.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, insira um ID válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
        atualizarExibicaoInicial();
    }

    // Alterna o status de favorita da receita carregada e persiste a alteração
    private void alternarStatus() {
        if (receitaEncontrada != null) {
            try {
                // Inverte o status
                boolean novoStatus = !receitaEncontrada.isFavorita();
                receitaEncontrada.setFavorita(novoStatus);
                
                // Atualiza no banco
                new ReceitaDAO().atualizar(receitaEncontrada);
                
                JOptionPane.showMessageDialog(this, "Status da receita atualizado para " + (novoStatus ? "FAVORITA" : "NÃO FAVORITA"), "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                // Atualiza a exibição
                atualizarExibicaoInicial(); 

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao atualizar status: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}