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

    private Receita receitaEmEdicao;

    public TelaAtualizarReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout(10,10));

        JLabel lblTitulo = new JLabel("ATUALIZAR RECEITA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

        // Search panel
        JPanel pnlBusca = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pnlBusca.setBorder(BorderFactory.createTitledBorder("Buscar Receita para Edição"));
        pnlBusca.add(new JLabel("ID da Receita:"));
        txtIdBusca = new JTextField(10);
        pnlBusca.add(txtIdBusca);
        JButton btnBuscar = new JButton("BUSCAR");
        pnlBusca.add(btnBuscar);
        add(pnlBusca, BorderLayout.PAGE_START);

      
        JPanel pnlEdicao = new JPanel();
        pnlEdicao.setLayout(new BoxLayout(pnlEdicao, BoxLayout.Y_AXIS));
        pnlEdicao.setBorder(BorderFactory.createTitledBorder("Dados da Receita"));
        pnlEdicao.setPreferredSize(new Dimension(600, 400));

        JPanel pnlNome = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlNome.add(new JLabel("Nome:"));
        txtNomeReceita = new JTextField(30);
        pnlNome.add(txtNomeReceita);
        pnlEdicao.add(pnlNome);

        JPanel pnlCat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlCat.add(new JLabel("Categoria:"));
        cmbCategoria = new JComboBox<>();
        carregarCategorias(cmbCategoria);
        pnlCat.add(cmbCategoria);
        pnlEdicao.add(pnlCat);

        pnlEdicao.add(new JLabel("Ingredientes:"));
        txtIngredientes = new JTextArea(6, 50);
        txtIngredientes.setLineWrap(true);
        txtIngredientes.setWrapStyleWord(true);
        pnlEdicao.add(new JScrollPane(txtIngredientes));

        pnlEdicao.add(new JLabel("Modo de Preparo:"));
        txtModoPreparo = new JTextArea(8, 50);
        txtModoPreparo.setLineWrap(true);
        txtModoPreparo.setWrapStyleWord(true);
        pnlEdicao.add(new JScrollPane(txtModoPreparo));

        add(pnlEdicao, BorderLayout.CENTER);

   //botões
        JPanel pnlBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10,10));
        btnAtualizar = new JButton("SALVAR ATUALIZAÇÕES");
        btnAtualizar.setEnabled(false);
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnAtualizar);
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);

        // ações
        btnBuscar.addActionListener(e -> buscarReceitaParaEdicao());
        btnAtualizar.addActionListener(e -> salvarAtualizacoes());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));

        limparCamposEdicao(false);
    }

    private void carregarCategorias(JComboBox<Categoria> cmb) {
        cmb.removeAllItems();
        try {
            List<Categoria> categorias = new CategoriaDAO().buscarTodos();
            if (categorias != null && !categorias.isEmpty()) {
                for (Categoria c : categorias) cmb.addItem(c);
            } else {
                Categoria none = new Categoria(); none.setNome("Nenhuma categoria encontrada");
                cmb.addItem(none);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar categorias: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCamposEdicao(boolean enabled) {
        txtNomeReceita.setText("");
        txtIngredientes.setText("");
        txtModoPreparo.setText("");
        cmbCategoria.setSelectedIndex(-1);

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
            Long id = Long.parseLong(txtIdBusca.getText().trim());
            Receita r = new ReceitaDAO().buscar(id);
            if (r != null) {
                receitaEmEdicao = r;
                txtNomeReceita.setText(r.getNome());
                txtIngredientes.setText(r.getIngredientes());
                txtModoPreparo.setText(r.getModoPreparo());
                if (r.getCategoria() != null) {
                    for (int i = 0; i < cmbCategoria.getItemCount(); i++) {
                        Categoria cat = cmbCategoria.getItemAt(i);
                        if (cat != null && cat.getId() != null && cat.getId().equals(r.getCategoria().getId())) {
                            cmbCategoria.setSelectedIndex(i);
                            break;
                        }
                    }
                }
                limparCamposEdicao(true);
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
            receitaEmEdicao.setNome(nome);
            receitaEmEdicao.setIngredientes(ingredientes);
            receitaEmEdicao.setModoPreparo(preparo);
            receitaEmEdicao.setCategoria(categoria);

            new ReceitaDAO().atualizar(receitaEmEdicao);
            JOptionPane.showMessageDialog(this, "Receita atualizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCamposEdicao(false);
            txtIdBusca.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao atualizar receita: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }
}