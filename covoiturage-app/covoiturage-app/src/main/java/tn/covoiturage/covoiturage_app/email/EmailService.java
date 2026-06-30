package tn.covoiturage.covoiturage_app.email;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendSimpleMessage(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@wayshare.tn");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email à " + to + " : " + e.getMessage());
        }
    }

    public void sendVerificationCode(String toEmail, String prenom, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Votre code de vérification - Covoiturage");
        message.setText(
                "Bonjour " + prenom + ",\n\n" +
                        "Voici votre code de vérification pour confirmer votre inscription :\n\n" +
                        code + "\n\n" +
                        "Ce code expire dans 10 minutes.\n\n" +
                        "Si vous n'avez pas demandé cette inscription, ignorez cet email.\n\n" +
                        "L'équipe Covoiturage"
        );
        mailSender.send(message);
    }

    public void sendPasswordResetCode(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Réinitialisation de votre mot de passe - WayShare");
        message.setText(
                "Bonjour,\n\n" +
                        "Vous avez demandé à réinitialiser votre mot de passe.\n\n" +
                        "Voici votre code de vérification :\n\n" +
                        code + "\n\n" +
                        "Ce code expire dans 10 minutes.\n\n" +
                        "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email — votre mot de passe actuel reste inchangé.\n\n" +
                        "L'équipe WayShare"
        );
        mailSender.send(message);
    }
    public void sendDocumentsIncomplete(String toEmail, String prenom, List<String> missingFields) {
        StringBuilder fieldsListText = new StringBuilder();
        for (String field : missingFields) {
            fieldsListText.append("- ").append(field).append("\n");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Dossier incomplet - WayShare");
        message.setText(
                "Bonjour " + prenom + ",\n\n" +
                        "Votre dossier de conducteur est incomplet. Les éléments suivants sont manquants :\n\n" +
                        fieldsListText +
                        "\nMerci de compléter votre dossier dès que possible pour pouvoir proposer des trajets.\n\n" +
                        "L'équipe WayShare"
        );
        mailSender.send(message);
    }

    public void sendDocumentsSubmitted(String toEmail, String prenom) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Dossier reçu - WayShare");
        message.setText(
                "Bonjour " + prenom + ",\n\n" +
                        "Nous avons bien reçu votre dossier complet (CIN, permis, assurance, carte grise, photos).\n\n" +
                        "Notre équipe va l'examiner et vous serez notifié par email dès que votre compte conducteur sera validé.\n\n" +
                        "Délai habituel : 24 à 48 heures.\n\n" +
                        "L'équipe WayShare"
        );
        mailSender.send(message);
    }

    public void sendDocumentsValidated(String toEmail, String prenom) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Compte conducteur vérifié ! - WayShare");
        message.setText(
                "Bonjour " + prenom + ",\n\n" +
                        "Félicitations ! Votre dossier a été validé par notre équipe.\n\n" +
                        "Vous pouvez désormais proposer des trajets sur WayShare.\n\n" +
                        "Bonne route !\n\n" +
                        "L'équipe WayShare"
        );
        mailSender.send(message);
    }

    public void sendDocumentsRefused(String toEmail, String prenom, String motif) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Dossier refusé - WayShare");
        message.setText(
                "Bonjour " + prenom + ",\n\n" +
                        "Votre dossier conducteur a été refusé pour le motif suivant :\n\n" +
                        motif + "\n\n" +
                        "Vous pouvez corriger les éléments concernés et resoumettre votre dossier.\n\n" +
                        "L'équipe WayShare"
        );
        mailSender.send(message);
    }
}