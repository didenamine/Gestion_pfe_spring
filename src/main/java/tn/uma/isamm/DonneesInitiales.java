package tn.uma.isamm;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import tn.uma.isamm.entities.Administrateur;
import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.entities.Etudiant;
import tn.uma.isamm.entities.Filiere;
import tn.uma.isamm.entities.Mention;
import tn.uma.isamm.entities.Niveau;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Resultat;
import tn.uma.isamm.entities.Role;
import tn.uma.isamm.entities.RoleJury;
import tn.uma.isamm.entities.Soutenance;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.entities.Utilisateur;
import tn.uma.isamm.repositories.EtudiantRepository;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.repositories.SoutenanceRepository;
import tn.uma.isamm.repositories.UtilisateurRepository;
import tn.uma.isamm.services.GestionParametres;

@Slf4j
@Component
public class DonneesInitiales implements CommandLineRunner {
	@Autowired
	UtilisateurRepository utilisateurRepository;
	@Autowired
	EtudiantRepository etudiantRepository;
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	SoutenanceRepository soutenanceRepository;
	@Autowired
	GestionParametres gestionParametres;
	@Autowired
	PasswordEncoder passwordEncoder;

	private String annee;

	@Override
	@Transactional
	public void run(String... args) {
		if (utilisateurRepository.count() > 0) {
			return;
		}
		annee = gestionParametres.getAnneeUniversitaire();

		Administrateur admin = new Administrateur();
		remplir(admin, "Admin", "Plateforme", "admin@isamm.tn", "admin123", Role.ADMINISTRATEUR);
		utilisateurRepository.save(admin);

		Enseignant trabelsi = enseignant("Trabelsi", "Sami", "sami.trabelsi@isamm.tn", 3);
		Enseignant gharbi = enseignant("Gharbi", "Leila", "leila.gharbi@isamm.tn", 4);
		Enseignant haddad = enseignant("Haddad", "Nizar", "nizar.haddad@isamm.tn", 2);
		Enseignant mansouri = enseignant("Mansouri", "Ines", "ines.mansouri@isamm.tn", 3);
		Enseignant jaziri = enseignant("Jaziri", "Walid", "walid.jaziri@isamm.tn", 3);

		Etudiant ferchichi = etudiant("Ferchichi", "Yassine", "yassine@isamm.tn", "ING001", Filiere.GENIE_LOGICIEL, Niveau.INGENIEUR);
		Etudiant ayari = etudiant("Ayari", "Rania", "rania@isamm.tn", "ING002", Filiere.GENIE_LOGICIEL, Niveau.INGENIEUR);
		Etudiant kefi = etudiant("Kefi", "Omar", "omar@isamm.tn", "ING003", Filiere.MULTIMEDIA, Niveau.INGENIEUR);
		Etudiant chaabane = etudiant("Chaabane", "Mehdi", "mehdi@isamm.tn", "ING004", Filiere.GENIE_LOGICIEL, Niveau.INGENIEUR);
		Etudiant bouazizi = etudiant("Bouazizi", "Salma", "salma@isamm.tn", "LIC001", Filiere.INFORMATIQUE, Niveau.LICENCE);
		Etudiant riahi = etudiant("Riahi", "Hamza", "hamza@isamm.tn", "LIC002", Filiere.INFORMATIQUE, Niveau.LICENCE);
		Etudiant jlassi = etudiant("Jlassi", "Nour", "nour@isamm.tn", "LIC003", Filiere.INFORMATIQUE, Niveau.LICENCE);
		Etudiant hammami = etudiant("Hammami", "Aziz", "aziz@isamm.tn", "LIC004", Filiere.INFORMATIQUE, Niveau.LICENCE);
		Etudiant sassi = etudiant("Sassi", "Fatma", "fatma@isamm.tn", "LIC005", Filiere.RESEAUX, Niveau.LICENCE);
		Etudiant mejri = etudiant("Mejri", "Khalil", "khalil@isamm.tn", "LIC006", Filiere.RESEAUX, Niveau.LICENCE);
		etudiant("Hamdi", "Ons", "ons@isamm.tn", "ING005", Filiere.RESEAUX, Niveau.INGENIEUR);

		Pfe stock = pfe("Plateforme de gestion des stocks en temps réel", "LogiPro", "Spring Boot, Angular, MySQL",
				StatutPfe.DEPOSE, null, ferchichi);
		pfe("Application mobile de télémédecine", "MediSys", "Flutter, Firebase", StatutPfe.VALIDE, null, ayari);
		pfe("Réalité augmentée pour le commerce en ligne", "CloudWay", "Unity, ARCore", StatutPfe.ENCADRE, trabelsi, kefi);
		Pfe chatbot = pfe("Chatbot de support client", "SoftNova", "Python, Rasa, React", StatutPfe.SOUTENANCE_PLANIFIEE,
				gharbi, bouazizi, riahi);
		Pfe bi = pfe("Tableau de bord décisionnel des ventes", "DataLink", "Power BI, Talend, SQL Server",
				StatutPfe.SOUTENU, mansouri, jlassi, hammami);
		Pfe erp = pfe("Module RH pour un ERP open source", "SoftNova", "Odoo, Python, PostgreSQL", StatutPfe.SOUTENU,
				jaziri, chaabane);
		Pfe supervision = pfe("Supervision réseau d'un campus", "CloudWay", "Zabbix, Grafana, Docker", StatutPfe.DEPOSE,
				null, sassi);
		supervision.setBinomeInvite(mejri);
		pfeRepository.save(supervision);
		stock.setEncadrantProfessionnel("M. Karim Ben Youssef");
		pfeRepository.save(stock);

		LocalDate prochainJour = LocalDate.now().plusDays(7).with(DayOfWeek.TUESDAY);
		soutenance(chatbot, prochainJour, LocalTime.of(9, 0), LocalTime.of(10, 0), "A12", trabelsi, haddad, null);
		LocalDate jourPasse = LocalDate.now().minusDays(10).with(DayOfWeek.WEDNESDAY);
		Soutenance sBi = soutenance(bi, jourPasse, LocalTime.of(10, 0), LocalTime.of(11, 0), "B04",
				jaziri, trabelsi, haddad);
		resultat(sBi, 16.5, "Excellent travail, présentation claire.");
		Soutenance sErp = soutenance(erp, jourPasse, LocalTime.of(14, 0), LocalTime.of(15, 0), "B04",
				mansouri, gharbi, null);
		resultat(sErp, 13.25, "Bon travail, la partie tests mérite d'être approfondie.");

		log.info("Données de démonstration créées (admin@isamm.tn / admin123)");
	}

	private void remplir(Utilisateur u, String nom, String prenom, String email, String motDePasse, Role role) {
		u.setNom(nom);
		u.setPrenom(prenom);
		u.setEmail(email);
		u.setMotDePasse(passwordEncoder.encode(motDePasse));
		u.setRole(role);
	}

	private Enseignant enseignant(String nom, String prenom, String email, int quota) {
		Enseignant e = new Enseignant();
		remplir(e, nom, prenom, email, "123456", Role.ENSEIGNANT);
		e.setQuotaMax(quota);
		return utilisateurRepository.save(e);
	}

	private Etudiant etudiant(String nom, String prenom, String email, String matricule, Filiere filiere,
			Niveau niveau) {
		Etudiant e = new Etudiant();
		remplir(e, nom, prenom, email, "123456", Role.ETUDIANT);
		e.setMatricule(matricule);
		e.setFiliere(filiere);
		e.setNiveau(niveau);
		return etudiantRepository.save(e);
	}

	private Pfe pfe(String titre, String entreprise, String technologies, StatutPfe statut, Enseignant encadrant,
			Etudiant... etudiants) {
		Pfe p = new Pfe();
		p.setTitre(titre);
		p.setDescription("Conception et réalisation : " + titre.toLowerCase() + ".");
		p.setEntreprise(entreprise);
		p.setTechnologies(technologies);
		p.setStatut(statut);
		p.setEncadrant(encadrant);
		p.setNiveau(etudiants[0].getNiveau());
		p.setFiliere(etudiants[0].getFiliere());
		p.setAnneeUniversitaire(annee);
		p.setDateDepot(LocalDate.now().minusDays(30));
		p = pfeRepository.save(p);
		for (Etudiant e : etudiants) {
			e.setPfe(p);
			p.getEtudiants().add(e);
			etudiantRepository.save(e);
		}
		return p;
	}

	private Soutenance soutenance(Pfe pfe, LocalDate date, LocalTime debut, LocalTime fin, String salle,
			Enseignant president, Enseignant rapporteur, Enseignant membre) {
		Soutenance s = new Soutenance();
		s.setPfe(pfe);
		s.setDateSoutenance(date);
		s.setHeureDebut(debut);
		s.setHeureFin(fin);
		s.setSalle(salle);
		s.ajouterMembre(pfe.getEncadrant(), RoleJury.ENCADRANT);
		s.ajouterMembre(president, RoleJury.PRESIDENT);
		s.ajouterMembre(rapporteur, RoleJury.RAPPORTEUR);
		if (membre != null) {
			s.ajouterMembre(membre, RoleJury.MEMBRE);
		}
		pfe.setSoutenance(s);
		return soutenanceRepository.save(s);
	}

	private void resultat(Soutenance s, double note, String remarques) {
		Resultat r = new Resultat();
		r.setSoutenance(s);
		r.setNote(note);
		r.setMention(Mention.depuisNote(note));
		r.setRemarques(remarques);
		r.setValide(true);
		r.setDateValidation(s.getDateSoutenance().plusDays(1));
		s.setResultat(r);
		soutenanceRepository.save(s);
	}
}
