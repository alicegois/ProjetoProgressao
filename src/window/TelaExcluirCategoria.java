package window;

import persistence.CategoriaDAO;
import model.Categoria;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

// TelaExcluirCategoria: painel que permite buscar uma categoria por ID e removê-la do banco.
// - Faz busca por ID usando CategoriaDAO.buscar
// - Mostra detalhes e habilita botão de confirmação de exclusão
// - Trata confirmação do usuário e chama CategoriaDAO.remover
public class TelaExcluirCategoria extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtIdCategoria;
    private JPanel pnlDetalhes;
    private JButton btnExcluir;
    private Categoria categoriaEncontrada; // Armazena a categoria para exclusão

	public TelaExcluirCategoria(JanelaPrincipal parent) {
        this.parentFrame = parent;
        
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        JLabel lblTitulo = new JLabel("EXCLUIR CATEGORIA");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        add(lblTitulo);

        // Campo de Busca
		gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("ID da Categoria:"));
        txtIdCategoria = new JTextField(10);
        gbc.gridx = 1; gbc.gridy = 1;
        add(txtIdCategoria);
        
        JButton btnBuscar = new JButton("BUSCAR");
        gbc.gridx = 2; gbc.gridy = 1;
        add(btnBuscar);

        // Painel de Detalhes
        pnlDetalhes = new JPanel(new GridLayout(2, 1));
        pnlDetalhes.setBorder(BorderFactory.createTitledBorder("Detalhes da Categoria"));
        pnlDetalhes.add(new JLabel("Use o botão BUSCAR acima."));
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        add(pnlDetalhes);
        gbc.weighty = 0;

        // Botões
        btnExcluir = new JButton("CONFIRMAR EXCLUSÃO");
        btnExcluir.setEnabled(false); // Inicia desabilitado
        JButton btnVoltar = new JButton("VOLTAR");
        
        JPanel pnlBotoes = new JPanel();
        pnlBotoes.add(btnExcluir);
        pnlBotoes.add(btnVoltar);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 3;
        add(pnlBotoes, gbc);
        
        // --- LÓGICA FUNCIONAL ---
        
        btnBuscar.addActionListener(e -> buscarCategoria());
        btnExcluir.addActionListener(e -> excluirCategoria());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    // Busca a categoria pelo ID informado e exibe detalhes
    private void buscarCategoria() {
        pnlDetalhes.removeAll();
        btnExcluir.setEnabled(false);
        categoriaEncontrada = null;

        try {
            Long id = Long.parseLong(txtIdCategoria.getText());
            CategoriaDAO dao = new CategoriaDAO();
            Categoria categoria = dao.buscar(id); // O método buscar retorna Categoria ou null

            if (categoria != null) {
                categoriaEncontrada = categoria;
                pnlDetalhes.setLayout(new GridLayout(3, 1));
                pnlDetalhes.add(new JLabel("ID: " + categoria.getId()));
                pnlDetalhes.add(new JLabel("Nome: " + categoria.getNome()));
                btnExcluir.setEnabled(true);
            } else {
                pnlDetalhes.setLayout(new GridLayout(1, 1));
                pnlDetalhes.add(new JLabel("Categoria com ID " + id + " não encontrada."));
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
    
    // Realiza a exclusão após confirmação do usuário
    private void excluirCategoria() {
        if (categoriaEncontrada != null) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir a categoria: " + categoriaEncontrada.getNome() + "?", 
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    new CategoriaDAO().remover(categoriaEncontrada);
                    JOptionPane.showMessageDialog(this, "Categoria excluída com sucesso.", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                    // Recarrega a tela de exclusão para estado inicial
                    parentFrame.trocarTela(new TelaExcluirCategoria(parentFrame));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}