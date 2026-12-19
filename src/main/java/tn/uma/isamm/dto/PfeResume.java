package tn.uma.isamm.dto;

import tn.uma.isamm.entities.Pfe;

/** Vue JSON d'un PFE pour l'API REST (sans les résultats, qui restent confidentiels). */
public record PfeResume(Long id, String titre, String statut, String entreprise, String anneeUniversitaire,
		String etudiants, String encadrant) {

	public static PfeResume de(Pfe pfe) {
		return new PfeResume(pfe.getId(), pfe.getTitre(), pfe.getStatut().getLibelle(), pfe.getEntreprise(),
				pfe.getAnneeUniversitaire(), pfe.getNomsEtudiants(),
				pfe.getEncadrant() == null ? null : pfe.getEncadrant().getNomComplet());
	}
}
