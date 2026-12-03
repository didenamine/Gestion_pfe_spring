package tn.uma.isamm.services;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Resultat;
import tn.uma.isamm.entities.Soutenance;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.repositories.ResultatRepository;

@Service
public class ExportCsv {
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	ResultatRepository resultatRepository;

	private static final String SEPARATEUR = ";";
	private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String exporterAffectations() {
		StringBuilder csv = new StringBuilder();
		ligne(csv, "Titre", "Étudiants", "Niveau", "Filière", "Entreprise", "Encadrant", "Statut", "Année universitaire");
		for (Pfe p : pfeRepository.findAllByOrderByDateDepotDesc()) {
			ligne(csv, p.getTitre(), p.getNomsEtudiants(), p.getNiveau().getLibelle(), p.getFiliere().getLibelle(),
					p.getEntreprise(), p.getEncadrant() == null ? "Sans encadrant" : p.getEncadrant().getNomComplet(),
					p.getStatut().getLibelle(), p.getAnneeUniversitaire());
		}
		return csv.toString();
	}

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String exporterResultats() {
		StringBuilder csv = new StringBuilder();
		ligne(csv, "Titre", "Étudiants", "Date de soutenance", "Salle", "Encadrant", "Note", "Mention", "Remarques");
		for (Resultat r : resultatRepository.findByValideTrueOrderByDateValidationDesc()) {
			Soutenance s = r.getSoutenance();
			Pfe p = s.getPfe();
			ligne(csv, p.getTitre(), p.getNomsEtudiants(), s.getDateSoutenance().format(FORMAT_DATE), s.getSalle(),
					p.getEncadrant().getNomComplet(), String.valueOf(r.getNote()), r.getMention().getLibelle(),
					r.getRemarques());
		}
		return csv.toString();
	}

	private void ligne(StringBuilder csv, String... valeurs) {
		for (int i = 0; i < valeurs.length; i++) {
			if (i > 0) {
				csv.append(SEPARATEUR);
			}
			csv.append(champ(valeurs[i]));
		}
		csv.append("\r\n");
	}

	private String champ(String valeur) {
		if (valeur == null) {
			return "";
		}
		return "\"" + valeur.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\"";
	}
}
