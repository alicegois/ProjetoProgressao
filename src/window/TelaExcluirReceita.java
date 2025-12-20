package window;

import persistence.ReceitaDAO;
import model.Receita;

import javax.swing.*;
import java.awt.*;

// TelaExcluirReceita: painel que permite buscar uma receita por ID e excluí-la do banco.
// Fluxo:
// 1) O usuário informa um ID e clica em BUSCAR -> chama ReceitaDAO.buscar(id)
// 2) Se encontrada, a receita é exibida no painel de detalhes e o botão CONFIRMAR EXCLUSÃO é habilitado
// 3) Ao confirmar, é exibida uma caixa de diálogo de confirmação; se confirmado, chama ReceitaDAO.remover
// 4) Em caso de erro, uma mensagem de erro é mostrada ao usuário
public class TelaExcluirReceita extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtIdReceita;
    private JPanel pnlDetalhes;
    private JButton btnExcluir;
    private Receita receitaEncontrada; 

	public TelaExcluirReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new GridBagLayout());

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("EXCLUIR RECEITA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        add(lblTitulo);

        // Campo de Busca
		gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("ID da Receita:"));
        txtIdReceita = new JTextField(10);
        gbc.gridx = 1; gbc.gridy = 1;
        add(txtIdReceita);
        
        JButton btnBuscar = new JButton("BUSCAR");
        gbc.gridx = 2; gbc.gridy = 1;
        add(btnBuscar);

        // Painel de Detalhes 
        pnlDetalhes = new JPanel(new GridLayout(4, 1));
        pnlDetalhes.setBorder(BorderFactory.createTitledBorder("Detalhes da Receita"));
        pnlDetalhes.add(new JLabel("Use o botão BUSCAR acima."));
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        add(pnlDetalhes);
        gbc.weighty = 0;

        // Botões
        btnExcluir = new JButton("CONFIRMAR EXCLUSÃO");
        btnExcluir.setEnabled(false);
        JButton btnVoltar = new JButton("VOLTAR");
        
        JPanel pnlBotoes = new JPanel();
        pnlBotoes.add(btnExcluir);
        pnlBotoes.add(btnVoltar);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 3;
        add(pnlBotoes);
        
        // --- LÓGICA FUNCIONAL ---
        btnBuscar.addActionListener(e -> buscarReceita());
        btnExcluir.addActionListener(e -> excluirReceita());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    // Busca a receita pelo ID informado e preenche o painel de detalhes
    private void buscarReceita() {
        pnlDetalhes.removeAll();
        btnExcluir.setEnabled(false);
        receitaEncontrada = null;

        try {
            Long id = Long.parseLong(txtIdReceita.getText());
            ReceitaDAO dao = new ReceitaDAO();
            Receita receita = dao.buscar(id); 

            if (receita != null) {
                receitaEncontrada = receita;
                pnlDetalhes.setLayout(new GridLayout(4, 1));
                pnlDetalhes.add(new JLabel("ID: " + receita.getId()));
                pnlDetalhes.add(new JLabel("Nome: " + receita.getNome()));
                pnlDetalhes.add(new JLabel("Categoria: " + (receita.getCategoria() != null ? receita.getCategoria().getNome() : "N/A")));
                pnlDetalhes.add(new JLabel("Favorita: " + (receita.isFavorita() ? "Sim" : "Não")));
                btnExcluir.setEnabled(true);
            } else {
                pnlDetalhes.setLayout(new GridLayout(1, 1));
                pnlDetalhes.add(new JLabel("Receita com ID " + id + " não encontrada."));
            }
        } catch (NumberFormatException ex) {
            pnlDetalhes.add(new JLabel("Por favor, insira um ID válido."));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            pnlDetalhes.add(new JLabel("Erro: " + ex.getMessage()));
        }
        pnlDetalhes.revalidate();
        pnlDetalhes.repaint();
    }
    
    // Solicita confirmação e exclui a receita encontrada
    private void excluirReceita() {
        if (receitaEncontrada != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir a receita: " + receitaEncontrada.getNome() + "?", 
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    new ReceitaDAO().remover(receitaEncontrada);
                    JOptionPane.showMessageDialog(this, "Receita excluída com sucesso.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    parentFrame.trocarTela(new TelaExcluirReceita(parentFrame));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}