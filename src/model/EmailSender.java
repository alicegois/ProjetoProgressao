// Utility class responsible for sending HTML emails via SMTP using Jakarta Mail.
// Notes:
// - Reads sender address from environment variable EMAIL_SENDER (fallback to a default address)
// - Reads SMTP credential from environment variable EMAIL_APP_PASSWORD (required)
// - Configured for Gmail SMTP over SSL (host smtp.gmail.com, port 465) by default
// - Returns boolean success/failure and prints debug information on failure
package model;

import java.util.Properties;
// Importações de Jakarta Mail
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class EmailSender {

    // --- ⚠️ CONFIGURAÇÕES DE EMAIL (ALTERE AQUI!) ⚠️ ---
    private static final String SENDER_EMAIL = System.getenv("EMAIL_SENDER") != null ? System.getenv("EMAIL_SENDER") : "alice.gois@academico.ifpb.edu.br";
    private static final String SENDER_PASSWORD = System.getenv("EMAIL_APP_PASSWORD");
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "465"; // Configuração SSL/465

    /**
     * Envia um email simples com corpo em formato HTML.
     * @param recipientEmail O endereço de e-mail do destinatário.
     * @param subject O assunto do e-mail.
     * @param body O corpo do e-mail (em HTML).
     * @return true se o envio foi bem-sucedido, false caso contrário.
     */
    public static boolean sendEmail(String recipientEmail, String subject, String body) {

        // Validate credentials
        if (SENDER_PASSWORD == null || SENDER_PASSWORD.isEmpty()) {
            System.err.println("EMAIL_APP_PASSWORD não configurada. Defina a variável de ambiente EMAIL_APP_PASSWORD com a senha de aplicativo antes de testar.");
            return false;
        }

        Properties props = new Properties();
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.auth", "true");

        // 🟢 Correção: Removida a propriedade 'socketFactory.class' e a 'socketFactory.port'.
        // Agora confiamos apenas no SSL/TLS explícito para a porta 465.
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.debug", "true");

        // 2. Criar a Sessão com Autenticação
        Session session = Session.getInstance(props, new Authenticator() {
            @Override // Adicione @Override para clareza
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            // 3. Criar a Mensagem
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);

            // Define o conteúdo como HTML
            message.setContent(body, "text/html; charset=utf-8");

            // 4. Enviar a Mensagem
            Transport.send(message);

            return true;
        } catch (MessagingException e) {
            System.err.println("Falha ao enviar e-mail. Verifique as credenciais e a configuração SMTP.");
            System.err.println("Detalhes do erro: " + e.getMessage());
            e.printStackTrace(); // Adicione para debug completo
            return false;
        }
    }
}