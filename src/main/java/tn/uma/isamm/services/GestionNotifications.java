package tn.uma.isamm.services;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import tn.uma.isamm.entities.Etudiant;
import tn.uma.isamm.entities.MembreJury;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Soutenance;

@Slf4j
@Service
public class GestionNotifications {
	@Autowired(required = false)
	JavaMailSender mailSender;
	@Value("${app.mail.actif:false}")
	boolean actif;
	@Value("${app.mail.expediteur:pfe@isamm.tn}")
	String expediteur;

	private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public void sujetValide(Pfe pfe) {
		for (Etudiant e : pfe.getEtudiants()) {
			envoyer(e.getEmail(), "Votre sujet de PFE a été validé",
					"Bonjour " + e.getNomComplet() + ",\n\nVotre sujet \"" + pfe.getTitre()
							+ "\" a été validé par l'administration. Il est maintenant visible par les enseignants.");
		}
	}

	public void encadrantChoisi(Pfe pfe) {
		for (Etudiant e : pfe.getEtudiants()) {
			envoyer(e.getEmail(), "Un encadrant a choisi votre sujet",
					"Bonjour " + e.getNomComplet() + ",\n\n" + pfe.getEncadrant().getNomComplet()
							+ " a choisi d'encadrer votre PFE \"" + pfe.getTitre() + "\".");
		}
	}

	public void convocation(Soutenance s) {
		String details = "Date : " + s.getDateSoutenance().format(FORMAT_DATE) + "\nHoraire : " + s.getHeureDebut()
				+ " - " + s.getHeureFin() + "\nSalle : " + s.getSalle() + "\nPFE : " + s.getPfe().getTitre();
		for (Etudiant e : s.getPfe().getEtudiants()) {
			envoyer(e.getEmail(), "Convocation à votre soutenance de PFE",
					"Bonjour " + e.getNomComplet() + ",\n\nVous êtes convoqué(e) à votre soutenance.\n\n" + details);
		}
		for (MembreJury m : s.getJury()) {
			envoyer(m.getEnseignant().getEmail(), "Convocation à un jury de soutenance",
					"Bonjour " + m.getEnseignant().getNomComplet() + ",\n\nVous êtes membre du jury en tant que "
							+ m.getRole().getLibelle() + ".\n\n" + details);
		}
	}

	private void envoyer(String destinataire, String sujet, String texte) {
		if (!actif || mailSender == null) {
			log.info("Email non envoyé (notifications désactivées) à {} : {}", destinataire, sujet);
			return;
		}
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom(expediteur);
			message.setTo(destinataire);
			message.setSubject(sujet);
			message.setText(texte);
			mailSender.send(message);
		} catch (MailException e) {
			log.warn("Échec de l'envoi de l'email à {} : {}", destinataire, e.getMessage());
		}
	}
}
