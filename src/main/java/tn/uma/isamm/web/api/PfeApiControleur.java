package tn.uma.isamm.web.api;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.uma.isamm.dto.PfeResume;
import tn.uma.isamm.entities.Etudiant;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.services.GestionUtilisateurs;

/**
 * Endpoints REST protégés par JWT. Les droits sont déclarés sur chaque méthode avec @PreAuthorize.
 * Réponses : 401 sans jeton valide, 403 si le rôle est insuffisant.
 */
@RestController
@RequestMapping("/api")
@Transactional(readOnly = true)
public class PfeApiControleur {

	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;

	/** Identité reconstruite à partir du jeton. */
	@GetMapping("/me")
	@PreAuthorize("isAuthenticated()")
	public Map<String, Object> moi(Authentication authentication) {
		return Map.of(
				"email", authentication.getName(),
				"roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
	}

	/** PFE de l'étudiant connecté (204 s'il n'en a pas encore). */
	@GetMapping("/etudiant/pfe")
	@PreAuthorize("hasRole('ETUDIANT')")
	public ResponseEntity<PfeResume> monPfe(Authentication authentication) {
		Etudiant etudiant = gestionUtilisateurs.chercherEtudiant(authentication.getName());
		return etudiant.getPfe() == null ? ResponseEntity.noContent().build()
				: ResponseEntity.ok(PfeResume.de(etudiant.getPfe()));
	}

	/** PFE encadrés par l'enseignant connecté. */
	@GetMapping("/enseignant/pfes")
	@PreAuthorize("hasRole('ENSEIGNANT')")
	public List<PfeResume> pfesEncadres(Authentication authentication) {
		return pfeRepository
				.findByEncadrantOrderByStatutAsc(gestionUtilisateurs.chercherEnseignant(authentication.getName()))
				.stream().map(PfeResume::de).toList();
	}

	/** Tous les PFE, du plus récent au plus ancien. */
	@GetMapping("/admin/pfes")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public List<PfeResume> tousLesPfe() {
		return pfeRepository.findAllByOrderByDateDepotDesc().stream().map(PfeResume::de).toList();
	}
}
