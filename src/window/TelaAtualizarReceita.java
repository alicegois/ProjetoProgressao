package window;

import persistence.CategoriaDAO;
import persistence.ReceitaDAO;
import model.Categoria;
import model.Receita;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TelaAtualizarReceita extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtIdBusca;
    private JTextField txtNomeReceita;
    private JComboBox<Categoria> cmbCategoria;
    private JTextArea txtIngredientes;
    private JTextArea txtModoPreparo;
    private JButton btnAtualizar;
    
    // Objeto para manter a referência da receita que está sendo editada
    private Receita receitaEmEdicao; 

	public TelaAtualizarReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("ATUALIZAR RECEITA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(lblTitulo, BorderLayout.NORTH);

        // Painel de Busca
        JPanel pnlBusca = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBusca.setBorder(BorderFactory.createTitledBorder("Buscar Receita para Edição"));
        pnlBusca.add(new JLabel("ID da Receita:"));
        txtIdBusca = new JTextField(10);
        pnlBusca.add(txtIdBusca);
        JButton btnBuscar = new JButton("BUSCAR");
        pnlBusca.add(btnBuscar);
        
        // Painel de Edição (Central)
        JPanel pnlEdicao = new JPanel(new GridBagLayout());
        pnlEdicao.setBorder(BorderFactory.createTitledBorder("Dados da Receita"));
        GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Inicializa os componentes
        txtNomeReceita = new JTextField(25);
        cmbCategoria = new JComboBox<>();
        txtIngredientes = new JTextArea(6, 25);
        txtModoPreparo = new JTextArea(8, 25);
        btnAtualizar = new JButton("SALVAR ATUALIZAÇÕES");
        btnAtualizar.setEnabled(false); // Desabilitado até que uma receita seja carregada
        
        // Adiciona labels e campos ao painel de edição
        gbc.gridx = 0; gbc.gridy = 0; pnlEdicao.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; pnlEdicao.add(txtNomeReceita, gbc);

        gbc.gridx = 0; gbc.gridy = 1; pnlEdicao.add(new JLabel("Categoria:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; pnlEdicao.add(cmbCategoria, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.NORTHWEST; pnlEdicao.add(new JLabel("Ingredientes:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weighty = 0.5; gbc.fill = GridBagConstraints.BOTH; pnlEdicao.add(new JScrollPane(txtIngredientes), gbc);
        gbc.weighty = 0; gbc.anchor = GridBagConstraints.CENTER; gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.NORTHWEST; pnlEdicao.add(new JLabel("Modo de Preparo:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; pnlEdicao.add(new JScrollPane(txtModoPreparo), gbc);
        gbc.weighty = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Adiciona os painéis ao BorderLayout
        add(pnlBusca, BorderLayout.NORTH);
        add(pnlEdicao, BorderLayout.CENTER);

        // Painel de Botões
        JPanel pnlBotoes = new JPanel();
        pnlBotoes.add(btnAtualizar);
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);
        
        // Carrega as categorias ao iniciar a tela
        carregarCategorias(cmbCategoria);
        limparCamposEdicao(false); // Limpa e desabilita inicialmente
        
        // --- LÓGICA FUNCIONAL ---
        btnBuscar.addActionListener(e -> buscarReceitaParaEdicao());
        btnAtualizar.addActionListener(e -> salvarAtualizacoes());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
    
    private void carregarCategorias(JComboBox<Categoria> cmb) {
        cmb.removeAllItems();
        try {
            List<Categoria> categorias = new CategoriaDAO().buscarTodos();
            if (categorias != null && !categorias.isEmpty()) {
                // Adiciona todas as categorias ao ComboBox
                categorias.forEach(cmb::addItem);
            } else {
                cmb.addItem(new Categoria() {{ setNome("Nenhuma categoria encontrada"); }});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar categorias: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limparCamposEdicao(boolean enabled) {
        txtNomeReceita.setText("");
        txtIngredientes.setText("");
        txtModoPreparo.setText("");
        cmbCategoria.setSelectedIndex(-1); // Nenhuma seleção
        
        txtNomeReceita.setEnabled(enabled);
        cmbCategoria.setEnabled(enabled);
        txtIngredientes.setEnabled(enabled);
        txtModoPreparo.setEnabled(enabled);
        btnAtualizar.setEnabled(enabled);
    }
    
    private void buscarReceitaParaEdicao() {
        receitaEmEdicao = null;
        limparCamposEdicao(false);
        
        try {
            Long id = Long.parseLong(txtIdBusca.getText());
            ReceitaDAO dao = new ReceitaDAO();
            Receita receita = dao.buscar(id); 

            if (receita != null) {
                receitaEmEdicao = receita;
                
                // Preenche os campos com os dados da receita
                txtNomeReceita.setText(receita.getNome());
                txtIngredientes.setText(receita.getIngredientes());
                txtModoPreparo.setText(receita.getModoPreparo());
                
                // Seleciona a categoria correta no JComboBox
                if (receita.getCategoria() != null) {
                    for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
                        Categoria cat = cmbCategoria.getItemAt(i);
                        if (cat != null && cat.getId().equals(receita.getCategoria().getId())) {
                            cmbCategoria.setSelectedIndex(i);
                            break;
                        }
                    }
                }
                
                limparCamposEdicao(true); // Habilita os campos para edição
                JOptionPane.showMessageDialog(this, "Receita carregada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(this, "Receita com ID " + id + " não encontrada.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, insira um ID válido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarAtualizacoes() {
        if (receitaEmEdicao == null) {
            JOptionPane.showMessageDialog(this, "Nenhuma receita carregada para edição.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String nome = txtNomeReceita.getText().trim();
        String ingredientes = txtIngredientes.getText().trim();
        String preparo = txtModoPreparo.getText().trim();
        Categoria categoria = (Categoria) cmbCategoria.getSelectedItem();
        
        if (nome.isEmpty() || ingredientes.isEmpty() || preparo.isEmpty() || categoria == null) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos obrigatórios e selecione uma Categoria.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Atualiza o objeto com os novos dados
            receitaEmEdicao.setNome(nome);
            receitaEmEdicao.setIngredientes(ingredientes);
            receitaEmEdicao.setModoPreparo(preparo);
            receitaEmEdicao.setCategoria(categoria);
            
            // Chama o método atualizar do DAO
            new ReceitaDAO().atualizar(receitaEmEdicao);
            
            JOptionPane.showMessageDialog(this, "Receita atualizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            
            // Limpa e desabilita os campos após a atualização
            limparCamposEdicao(false);
            txtIdBusca.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar receita: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }
}