package window;

import persistence.CategoriaDAO;
import model.Categoria; // Assumindo a existência da classe model.Categoria

import javax.swing.*;
import java.awt.*;

// TelaAdicionarCategoria: versão simplificada para permitir edição pelo WindowBuilder.
public class TelaAdicionarCategoria extends JPanel {

    private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;
    private JTextField txtNomeCategoria;
    private JTextArea txtDescricao;

    public TelaAdicionarCategoria(JanelaPrincipal parent) {
        this.parentFrame = parent;

        setLayout(new BorderLayout(10, 10));

        // Título
        JLabel lblTitulo = new JLabel("ADICIONAR NOVA CATEGORIA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
        add(lblTitulo, BorderLayout.NORTH);

        // Painel central com os campos, estruturado de forma simples para WindowBuilder
        JPanel pnlCentro = new JPanel();
        pnlCentro.setLayout(new BoxLayout(pnlCentro, BoxLayout.Y_AXIS));
        pnlCentro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Linha Nome
        JPanel pnlNome = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlNome.add(new JLabel("Nome:"));
        txtNomeCategoria = new JTextField(25);
        pnlNome.add(txtNomeCategoria);
        pnlCentro.add(pnlNome);

        // Linha Descrição (label + textarea)
        JPanel pnlDescLabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlDescLabel.add(new JLabel("Descrição:"));
        pnlCentro.add(pnlDescLabel);

        txtDescricao = new JTextArea(6, 30);
        pnlDescLabel.add(txtDescricao);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);

        add(pnlCentro, BorderLayout.CENTER);

        // Botões
        JPanel pnlBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnSalvar = new JButton("SALVAR");
        JButton btnLimpar = new JButton("LIMPAR");
        JButton btnVoltar = new JButton("VOLTAR");
        pnlBotoes.add(btnSalvar);
        pnlBotoes.add(btnLimpar);
        pnlBotoes.add(btnVoltar);
        add(pnlBotoes, BorderLayout.SOUTH);

        // --- LÓGICA FUNCIONAL ---
        btnSalvar.addActionListener(e -> salvarCategoria());
        btnLimpar.addActionListener(e -> limparCampos());
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
    }

    private void salvarCategoria() {
        String nome = txtNomeCategoria.getText().trim();
        String descricao = txtDescricao.getText().trim();

        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O campo 'Nome' é obrigatório.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (new CategoriaDAO().buscarPorNomeExato(nome).isPresent()) {
                JOptionPane.showMessageDialog(this, "Categoria com este nome já existe.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Categoria novaCategoria = new Categoria();
            novaCategoria.setNome(nome);
            novaCategoria.setDescricao(descricao);

            new CategoriaDAO().criar(novaCategoria);

            JOptionPane.showMessageDialog(this, "Categoria cadastrada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparCampos();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar categoria: " + ex.getMessage(), "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparCampos() {
        txtNomeCategoria.setText("");
        txtDescricao.setText("");
    }
}