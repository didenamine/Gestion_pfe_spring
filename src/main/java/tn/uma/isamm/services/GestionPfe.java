package tn.uma.isamm.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.dto.RechercheForm;
import tn.uma.isamm.dto.SujetForm;
import tn.uma.isamm.entities.Etudiant;
import tn.uma.isamm.entities.Niveau;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Role;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.entities.Utilisateur;
import tn.uma.isamm.repositories.EtudiantRepository;
import tn.uma.isamm.repositories.PfeRepository;

@Service
public class GestionPfe {
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	EtudiantRepository etudiantRepository;
	@Autowired
	GestionParametres gestionParametres;
	@Autowired
	GestionNotifications gestionNotifications;

	private static final Set<String> CHAMPS_TRI = Set.of("titre", "entreprise", "statut", "filiere", "dateDepot",
			"anneeUniversitaire");

	public Pfe chercherPfe(Long id) {
		return pfeRepository.findById(id).orElseThrow(() -> new RegleMetierException("PFE introuvable"));
	}

	public void changerStatut(Pfe pfe, StatutPfe cible) {
		if (!pfe.getStatut().peutPasserA(cible)) {
			throw new RegleMetierException("Transition interdite : " + pfe.getStatut().getLibelle() + " vers "
					+ cible.getLibelle());
		}
		pfe.setStatut(cible);
	}

	@Transactional
	@PreAuthorize("hasRole('ETUDIANT')")
	public Pfe deposerSujet(Etudiant etudiant, SujetForm form) {
		if (etudiant.getPfe() != null) {
			throw new RegleMetierException("Vous appartenez déjà à un PFE, un étudiant ne peut appartenir qu'à un seul PFE");
		}
		Pfe pfe = new Pfe();
		remplir(pfe, form);
		pfe.setNiveau(etudiant.getNiveau());
		pfe.setFiliere(etudiant.getFiliere());
		pfe.setAnneeUniversitaire(gestionParametres.getAnneeUniversitaire());
		pfe.setStatut(StatutPfe.DEPOSE);
		pfe.setDateDepot(LocalDate.now());
		pfe.setBinomeInvite(verifierBinome(etudiant, null, form.getMatriculeBinome()));
		pfe = pfeRepository.save(pfe);
		etudiant.setPfe(pfe);
		pfe.getEtudiants().add(etudiant);
		etudiantRepository.save(etudiant);
		return pfe;
	}

	@Transactional
	@PreAuthorize("hasRole('ETUDIANT')")
	public Pfe modifierSujet(Etudiant etudiant, SujetForm form) {
		Pfe pfe = etudiant.getPfe();
		if (pfe == null) {
			throw new RegleMetierException("Vous n'avez pas encore déposé de sujet");
		}
		if (pfe.getStatut() != StatutPfe.DEPOSE) {
			throw new RegleMetierException("Le sujet ne peut plus être modifié après sa validation");
		}
		remplir(pfe, form);
		if (!pfe.isComplet()) {
			pfe.setBinomeInvite(verifierBinome(etudiant, pfe, form.getMatriculeBinome()));
		}
		return pfeRepository.save(pfe);
	}

	@Transactional
	@PreAuthorize("hasRole('ETUDIANT')")
	public void supprimerSujet(Etudiant etudiant) {
		Pfe pfe = etudiant.getPfe();
		if (pfe == null) {
			throw new RegleMetierException("Vous n'avez aucun sujet à supprimer");
		}
		if (pfe.getStatut() != StatutPfe.DEPOSE) {
			throw new RegleMetierException("Un sujet validé ne peut plus être supprimé");
		}
		for (Etudiant e : pfe.getEtudiants()) {
			e.setPfe(null);
			etudiantRepository.save(e);
		}
		pfeRepository.delete(pfe);
	}

	public List<Pfe> invitationsEnAttente(Etudiant etudiant) {
		return pfeRepository.findByBinomeInvite(etudiant);
	}

	@Transactional
	@PreAuthorize("hasRole('ETUDIANT')")
	public void confirmerBinome(Etudiant etudiant, Long pfeId) {
		Pfe pfe = verifierInvitation(etudiant, pfeId);
		if (etudiant.getPfe() != null) {
			throw new RegleMetierException("Vous appartenez déjà à un PFE, refusez cette invitation");
		}
		pfe.setBinomeInvite(null);
		pfe.getEtudiants().add(etudiant);
		etudiant.setPfe(pfe);
		etudiantRepository.save(etudiant);
		pfeRepository.save(pfe);
	}

	@Transactional
	@PreAuthorize("hasRole('ETUDIANT')")
	public void refuserBinome(Etudiant etudiant, Long pfeId) {
		Pfe pfe = verifierInvitation(etudiant, pfeId);
		pfe.setBinomeInvite(null);
		pfeRepository.save(pfe);
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Pfe validerSujet(Long pfeId) {
		Pfe pfe = chercherPfe(pfeId);
		if (!pfe.isComplet()) {
			throw new RegleMetierException("Le binôme n'a pas encore confirmé sa participation à ce PFE");
		}
		changerStatut(pfe, StatutPfe.VALIDE);
		pfeRepository.save(pfe);
		gestionNotifications.sujetValide(pfe);
		return pfe;
	}

	public Pfe consulterPfe(Long pfeId, Utilisateur utilisateur) {
		Pfe pfe = chercherPfe(pfeId);
		if (!peutConsulter(pfe, utilisateur)) {
			throw new AccessDeniedException("Vous n'avez pas accès à ce PFE");
		}
		return pfe;
	}

	public boolean peutConsulter(Pfe pfe, Utilisateur utilisateur) {
		if (utilisateur.getRole() == Role.ADMINISTRATEUR) {
			return true;
		}
		if (utilisateur.getRole() == Role.ETUDIANT) {
			return pfe.contientEtudiant(utilisateur.getId());
		}
		boolean disponible = pfe.getStatut() == StatutPfe.VALIDE && pfe.getEncadrant() == null;
		boolean encadrant = pfe.getEncadrant() != null && pfe.getEncadrant().getId().equals(utilisateur.getId());
		boolean jury = pfe.getSoutenance() != null && pfe.getSoutenance().contientMembre(utilisateur.getId());
		return disponible || encadrant || jury;
	}

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Page<Pfe> rechercher(RechercheForm form) {
		String entreprise = vide(form.getEntreprise()) ? null : form.getEntreprise().trim();
		String annee = vide(form.getAnnee()) ? null : form.getAnnee().trim();
		return pfeRepository.rechercher(form.getStatut(), form.getFiliere(), entreprise, form.getEncadrantId(), annee,
				pagination(form));
	}

	public PageRequest pagination(RechercheForm form) {
		String champ = CHAMPS_TRI.contains(form.getTri()) ? form.getTri() : "dateDepot";
		Sort sort = "asc".equals(form.getSens()) ? Sort.by(champ).ascending() : Sort.by(champ).descending();
		int taille = form.getTaille() < 1 || form.getTaille() > 50 ? 5 : form.getTaille();
		return PageRequest.of(Math.max(form.getPage(), 0), taille, sort.and(Sort.by("id")));
	}

	public List<String> listerAnnees() {
		return pfeRepository.listerAnnees();
	}

	private Pfe verifierInvitation(Etudiant etudiant, Long pfeId) {
		Pfe pfe = chercherPfe(pfeId);
		if (pfe.getBinomeInvite() == null || !pfe.getBinomeInvite().getId().equals(etudiant.getId())) {
			throw new AccessDeniedException("Cette invitation ne vous concerne pas");
		}
		return pfe;
	}

	private Etudiant verifierBinome(Etudiant etudiant, Pfe pfeActuel, String matricule) {
		if (etudiant.getNiveau() == Niveau.INGENIEUR) {
			if (!vide(matricule)) {
				throw new RegleMetierException("Un étudiant ingénieur dépose son sujet seul (monôme)");
			}
			return null;
		}
		if (vide(matricule)) {
			throw new RegleMetierException("Un étudiant de licence doit déclarer son binôme");
		}
		Etudiant binome = etudiantRepository.findByMatricule(matricule.trim().toUpperCase())
				.orElseThrow(() -> new RegleMetierException("Aucun étudiant avec le matricule " + matricule));
		if (binome.getId().equals(etudiant.getId())) {
			throw new RegleMetierException("Vous ne pouvez pas être votre propre binôme");
		}
		if (binome.getNiveau() != Niveau.LICENCE) {
			throw new RegleMetierException("Le binôme doit être un étudiant de licence");
		}
		if (binome.getFiliere() != etudiant.getFiliere()) {
			throw new RegleMetierException("Le binôme doit appartenir à la même filière");
		}
		if (binome.getPfe() != null) {
			throw new RegleMetierException(binome.getNomComplet() + " appartient déjà à un PFE");
		}
		boolean dejaInvite = pfeRepository.findByBinomeInvite(binome).stream()
				.anyMatch(p -> pfeActuel == null || !p.getId().equals(pfeActuel.getId()));
		if (dejaInvite) {
			throw new RegleMetierException(binome.getNomComplet() + " a déjà une invitation de binôme en attente");
		}
		return binome;
	}

	private void remplir(Pfe pfe, SujetForm form) {
		pfe.setTitre(form.getTitre().trim());
		pfe.setDescription(form.getDescription().trim());
		pfe.setTechnologies(form.getTechnologies().trim());
		pfe.setEntreprise(form.getEntreprise().trim());
		pfe.setEncadrantProfessionnel(vide(form.getEncadrantProfessionnel()) ? null : form.getEncadrantProfessionnel().trim());
	}

	private boolean vide(String valeur) {
		return valeur == null || valeur.isBlank();
	}
}
