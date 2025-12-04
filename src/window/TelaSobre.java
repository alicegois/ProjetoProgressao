package window;

import javax.swing.*;
import java.awt.*;

public class TelaSobre extends JPanel {

	private static final long serialVersionUID = 1L;
    private final JanelaPrincipal parentFrame;

	public TelaSobre(JanelaPrincipal parent) {
        this.parentFrame = parent;
        setLayout(new GridBagLayout()); // Centraliza o conteúdo

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel lblTitulo = new JLabel("APLICAÇÃO PORTFÓLIO DE RECEITAS");
        lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 20));
        add(lblTitulo, gbc);

        gbc.gridy++;
        JLabel lblVersao = new JLabel("Versão 1.0 - Persistence com JPA/Hibernate");
        lblVersao.setFont(new Font("Tahoma", Font.PLAIN, 14));
        add(lblVersao, gbc);

        gbc.gridy++;
        JSeparator separator = new JSeparator();
        separator.setPreferredSize(new Dimension(300, 5));
        add(separator, gbc);
        
        gbc.gridy++;
        JLabel lblDesenvolvedor = new JLabel("Desenvolvido por Maria Alice de Góis Neves");
        lblDesenvolvedor.setFont(new Font("Tahoma", Font.BOLD, 14));
        add(lblDesenvolvedor, gbc);

        gbc.gridy++;
        JLabel lblEmail = new JLabel("Email: alice.gois@academico.ifpb.edu.br");
        lblEmail.setFont(new Font("Tahoma", Font.ITALIC, 14));
        add(lblEmail, gbc);
        
        gbc.gridy++;
        JButton btnVoltar = new JButton("VOLTAR");
        add(btnVoltar, gbc);
        
        // Ação do botão
        btnVoltar.addActionListener(e -> parentFrame.trocarTela(new JPanel()));
	}
}