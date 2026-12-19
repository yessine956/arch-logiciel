package tn.unishop.service;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class NotificationService {

    public void envoyerConfirmation(
            String destinataire,
            String nom,
            int commandeId) throws MessagingException {

        String expediteur = System.getenv("UNISHOP_MAIL_USER");
        String password = System.getenv("UNISHOP_MAIL_PASSWORD");

        if (expediteur == null || password == null
                || expediteur.isBlank() || password.isBlank()) {
            throw new MessagingException(
                "Identifiants SMTP non configurés."
            );
        }

        Properties props = new Properties();

        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.checkserveridentity", "true");
        props.put("mail.smtp.connectiontimeout", "5000");
        props.put("mail.smtp.timeout", "5000");
        props.put("mail.smtp.writetimeout", "5000");

        Session session = Session.getInstance(
            props,
            new Authenticator() {
                @Override
                protected PasswordAuthentication
                        getPasswordAuthentication() {
                    return new PasswordAuthentication(
                        expediteur, password
                    );
                }
            }
        );

        Message message = new MimeMessage(session);

        InternetAddress adresse = new InternetAddress(
            destinataire, true
        );
        adresse.validate();

        message.setFrom(new InternetAddress(expediteur));

        message.setRecipient(
            Message.RecipientType.TO,
            adresse
        );

        message.setSubject(
            "UniShop - Confirmation de commande #" + commandeId
        );

        message.setText(
            "Bonjour " + nom + ",\n\n"
            + "Votre commande #" + commandeId
            + " a bien été enregistrée.\n\n"
            + "Merci pour votre confiance.\n\n"
            + "L'équipe UniShop"
        );

        Transport.send(message);
    }
}