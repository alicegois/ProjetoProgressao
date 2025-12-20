package window;

import persistence.CategoriaDAO;
import persistence.ReceitaDAO;
import model.Categoria;
import model.Receita;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TelaAdicionarReceita extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtNomeReceita;
    private JComboBox<Categoria> cmbCategoria;
    private JTextArea txtIngredientes;
    private JTextArea txtModoPreparo;

	public TelaAdicionarReceita(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout(10,10));

        JLabel lblTitulo = new JLabel("ADICIONAR NOVA RECEITA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel pnlCentro = new JPanel();
        pnlCentro.setLayout(new BoxLayout(pnlCentro, BoxLayout.Y_AXIS));
        pnlCentro.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Nome
        JPanel pnlNome = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlNome.add(new JLabel("Nome:"));
        txtNomeReceita = new JTextField(30);
        pnlNome.add(txtNomeReceita);
        pnlCentro.add(pnlNome);

        // Categoria
        JPanel pnlCat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlCat.add(new JLabel("Categoria:"));
        cmbCategoria = new JComboBox<>();
        carregarCategorias(cmbCategoria);
        pnlCat.add(cmbCategoria);
        pnlCentro.add(pnlCat);

        // Ingredientes
        JPanel pnlIngLabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlIngLabel.add(new JLabel("Ingredientes:"));
        pnlCentro.add(pnlIngLabel);
        txtIngredientes = new JTextArea(6, 40);
        txtIngredientes.setLineWrap(true);
        txtIngredientes.setWrapStyleWord(true);
        pnlCentro.add(new JScrollPane(txtIngredientes));

        // Modo de Preparo
        JPanel pnlPrepLabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlPrepLabel.add(new JLabel("Modo de Preparo:"));
        pnlCentro.add(pnlPrepLabel);
        txtModoPreparo = new JTextArea(8, 40);
        txtModoPreparo.setLineWrap(true);
        txtModoPreparo.setWrapStyleWord(true);
        pnlCentro.add(new JScrollPane(txtModoPreparo));

        add(pnlCentro, BorderLayout.CENTER);

        // Botões
        JPanel pnlBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnSalvar = new JButton("SALVAR RECEITA");
        JButton btnLimpar = new JButton("LIMPAR");
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnSalvar);
        pnlBotoes.add(btnLimpar);
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);

        // Ações dos botões
        btnSalvar.addActionListener(e -> salvarReceita());
        btnLimpar.addActionListener(e -> limparCampos());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
    }

    // Carrega categorias do banco e popula o JComboBox
    private void carregarCategorias(JComboBox<Categoria> cmb) {
        cmb.removeAllItems();
        try {
            List<Categoria> categorias = new CategoriaDAO().buscarTodos();
            if (categorias != null && !categorias.isEmpty()) {
                Categoria placeholder = new Categoria(); placeholder.setNome("-- Selecione --");
                cmb.addItem(placeholder);
                for (Categoria c : categorias) cmb.addItem(c);
            } else {
                Categoria none = new Categoria(); none.setNome("Nenhuma categoria encontrada");
                cmb.addItem(none);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar categorias: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarReceita() {
        String nome = txtNomeReceita.getText().trim();
        String ingredientes = txtIngredientes.getText().trim();
        String preparo = txtModoPreparo.getText().trim();
        Categoria categoria = (Categoria) cmbCategoria.getSelectedItem();

        if (nome.isEmpty() || ingredientes.isEmpty() || preparo.isEmpty() || categoria == null || (categoria.getId() == null && "-- Selecione --".equals(categoria.getNome()))) {
            JOptionPane.showMessageDialog(this, "Preencha o Nome, Ingredientes, Modo de Preparo e selecione uma Categoria.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Receita novaReceita = new Receita();
            novaReceita.setNome(nome);
            novaReceita.setIngredientes(ingredientes);
            novaReceita.setModoPreparo(preparo);
            novaReceita.setCategoria(categoria);

            new ReceitaDAO().criar(novaReceita);
            JOptionPane.showMessageDialog(this, "Receita salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar receita: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        txtNomeReceita.setText("");
        txtIngredientes.setText("");
        txtModoPreparo.setText("");
        if (cmbCategoria.getItemCount() > 0) cmbCategoria.setSelectedIndex(0);
    }
}