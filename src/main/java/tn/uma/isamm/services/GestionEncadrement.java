package tn.uma.isamm.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.repositories.EnseignantRepository;
import tn.uma.isamm.repositories.PfeRepository;

@Service
public class GestionEncadrement {
	@Autowired
	private EnseignantRepository enseignantRepository;
	@Autowired
	private PfeRepository pfeRepository;
	@Autowired
	private GestionParametres gestionParametres;
	@Autowired
	private GestionPfe gestionPfe;

	@PreAuthorize("hasRole('ENSEIGNANT')")
	public Page<Pfe> listerSujetsDisponibles(int page) {
		return pfeRepository.findByStatutAndEncadrantIsNullOrderByDateDepotAsc(
				StatutPfe.VALIDE, PageRequest.of(Math.max(page, 0), 10));
	}

	@PreAuthorize("hasRole('ENSEIGNANT')")
	public List<Pfe> listerPfesEncadres(Enseignant enseignant) {
		return pfeRepository.findByEncadrantOrderByStatutAsc(enseignant);
	}

	public long compterEncadres(Enseignant enseignant) {
		return pfeRepository.countByEncadrantAndAnneeUniversitaire(
				enseignant, gestionParametres.getAnneeUniversitaire());
	}

	public boolean verifierQuota(Long enseignantId) {
		Enseignant enseignant = enseignantRepository.findById(enseignantId)
				.orElseThrow(() -> new RegleMetierException("Enseignant introuvable"));
		return compterEncadres(enseignant) < enseignant.getQuotaMax();
	}

	@Transactional
	@PreAuthorize("hasRole('ENSEIGNANT')")
	public void choisirSujet(Long enseignantId, Long pfeId) {
		Enseignant enseignant = enseignantRepository.findById(enseignantId)
				.orElseThrow(() -> new RegleMetierException("Enseignant introuvable"));
		Pfe pfe = gestionPfe.chercherPfe(pfeId);

		if (pfe.getEncadrant() != null) {
			throw new RegleMetierException("Ce PFE possède déjà un encadrant");
		}
		if (pfe.getStatut() != StatutPfe.VALIDE) {
			throw new RegleMetierException("Ce sujet n'est pas disponible pour l'encadrement");
		}
		if (compterEncadres(enseignant) >= enseignant.getQuotaMax()) {
			throw new RegleMetierException("Vous avez atteint votre quota maximal d'encadrement ("
					+ enseignant.getQuotaMax() + ")");
		}

		pfe.setEncadrant(enseignant);
		gestionPfe.changerStatut(pfe, StatutPfe.ENCADRE);
		pfeRepository.save(pfe);
	}
}
