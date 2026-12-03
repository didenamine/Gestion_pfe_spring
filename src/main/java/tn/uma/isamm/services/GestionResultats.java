package tn.uma.isamm.services;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.dto.ResultatForm;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Resultat;
import tn.uma.isamm.entities.Role;
import tn.uma.isamm.entities.Soutenance;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.entities.Utilisateur;
import tn.uma.isamm.repositories.ResultatRepository;
import tn.uma.isamm.repositories.SoutenanceRepository;

@Service
public class GestionResultats {
	@Autowired
	ResultatRepository resultatRepository;
	@Autowired
	SoutenanceRepository soutenanceRepository;
	@Autowired
	GestionSoutenances gestionSoutenances;
	@Autowired
	GestionPfe gestionPfe;

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Resultat enregistrer(Long soutenanceId, ResultatForm form) {
		Soutenance s = gestionSoutenances.chercherSoutenance(soutenanceId);
		if (s.getDateSoutenance().isAfter(LocalDate.now())) {
			throw new RegleMetierException("Le résultat ne peut être saisi qu'après la date de la soutenance");
		}
		Resultat r = s.getResultat();
		if (r == null) {
			r = new Resultat();
			r.setSoutenance(s);
			s.setResultat(r);
		}
		if (r.isValide()) {
			throw new RegleMetierException("Le résultat est déjà validé, il ne peut plus être modifié");
		}
		r.setNote(form.getNote());
		r.setMention(form.getMention());
		r.setRemarques(form.getRemarques() == null ? null : form.getRemarques().trim());
		return resultatRepository.save(r);
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Resultat valider(Long soutenanceId) {
		Soutenance s = gestionSoutenances.chercherSoutenance(soutenanceId);
		Resultat r = s.getResultat();
		if (r == null) {
			throw new RegleMetierException("Il faut d'abord saisir la note et la mention");
		}
		if (r.isValide()) {
			throw new RegleMetierException("Ce résultat est déjà validé");
		}
		r.setValide(true);
		r.setDateValidation(LocalDate.now());
		gestionPfe.changerStatut(s.getPfe(), StatutPfe.SOUTENU);
		return resultatRepository.save(r);
	}

	public boolean peutConsulter(Utilisateur utilisateur, Pfe pfe) {
		if (utilisateur.getRole() == Role.ADMINISTRATEUR) {
			return true;
		}
		Soutenance s = pfe.getSoutenance();
		if (s == null) {
			return false;
		}
		if (utilisateur.getRole() == Role.ENSEIGNANT) {
			return s.contientMembre(utilisateur.getId());
		}
		return pfe.contientEtudiant(utilisateur.getId());
	}

	public Resultat consulter(Utilisateur utilisateur, Pfe pfe) {
		if (!peutConsulter(utilisateur, pfe)) {
			throw new AccessDeniedException("Le résultat de ce PFE est confidentiel");
		}
		Soutenance s = pfe.getSoutenance();
		Resultat r = s == null ? null : s.getResultat();
		if (r != null && utilisateur.getRole() == Role.ETUDIANT && !r.isValide()) {
			return null;
		}
		return r;
	}
}
