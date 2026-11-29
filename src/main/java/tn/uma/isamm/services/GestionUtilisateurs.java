package tn.uma.isamm.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.dto.InscriptionForm;
import tn.uma.isamm.dto.UtilisateurForm;
import tn.uma.isamm.entities.Administrateur;
import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.entities.Etudiant;
import tn.uma.isamm.entities.Role;
import tn.uma.isamm.entities.Utilisateur;
import tn.uma.isamm.repositories.EnseignantRepository;
import tn.uma.isamm.repositories.EtudiantRepository;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.repositories.UtilisateurRepository;

@Service
public class GestionUtilisateurs {
	@Autowired
	UtilisateurRepository utilisateurRepository;
	@Autowired
	EtudiantRepository etudiantRepository;
	@Autowired
	EnseignantRepository enseignantRepository;
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	GestionParametres gestionParametres;
	@Autowired
	PasswordEncoder passwordEncoder;

	public Utilisateur chercherParEmail(String email) {
		return utilisateurRepository.findByEmail(email)
				.orElseThrow(() -> new RegleMetierException("Utilisateur introuvable"));
	}

	public Etudiant chercherEtudiant(String email) {
		return etudiantRepository.findByEmail(email)
				.orElseThrow(() -> new RegleMetierException("Étudiant introuvable"));
	}

	public Enseignant chercherEnseignant(String email) {
		return enseignantRepository.findByEmail(email)
				.orElseThrow(() -> new RegleMetierException("Enseignant introuvable"));
	}

	public Enseignant chercherEnseignant(Long id) {
		return enseignantRepository.findById(id)
				.orElseThrow(() -> new RegleMetierException("Enseignant introuvable"));
	}

	public List<Enseignant> listerEnseignants() {
		return enseignantRepository.findAllByOrderByNomAsc();
	}

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Page<Utilisateur> listerUtilisateurs(Role role, int page) {
		PageRequest pageRequest = PageRequest.of(Math.max(page, 0), 10, Sort.by("role").and(Sort.by("nom")));
		if (role == null) {
			return utilisateurRepository.findAll(pageRequest);
		}
		return utilisateurRepository.findByRole(role, pageRequest);
	}

	@Transactional
	public Etudiant inscrireEtudiant(InscriptionForm form) {
		String email = form.getEmail().trim().toLowerCase();
		String matricule = form.getMatricule().trim().toUpperCase();
		if (utilisateurRepository.existsByEmail(email)) {
			throw new RegleMetierException("Cet email est déjà utilisé");
		}
		if (etudiantRepository.existsByMatricule(matricule)) {
			throw new RegleMetierException("Ce matricule est déjà utilisé");
		}
		Etudiant e = new Etudiant();
		e.setNom(form.getNom().trim());
		e.setPrenom(form.getPrenom().trim());
		e.setEmail(email);
		e.setMatricule(matricule);
		e.setFiliere(form.getFiliere());
		e.setNiveau(form.getNiveau());
		e.setMotDePasse(passwordEncoder.encode(form.getMotDePasse()));
		e.setRole(Role.ETUDIANT);
		return etudiantRepository.save(e);
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Utilisateur creerUtilisateur(UtilisateurForm form) {
		String email = form.getEmail().trim().toLowerCase();
		if (utilisateurRepository.existsByEmail(email)) {
			throw new RegleMetierException("Cet email est déjà utilisé");
		}
		Utilisateur u;
		if (form.getRole() == Role.ENSEIGNANT) {
			Enseignant enseignant = new Enseignant();
			enseignant.setQuotaMax(form.getQuotaMax());
			u = enseignant;
		} else if (form.getRole() == Role.ADMINISTRATEUR) {
			u = new Administrateur();
		} else {
			throw new RegleMetierException("Les étudiants doivent s'inscrire eux-mêmes via le formulaire d'inscription");
		}
		u.setNom(form.getNom().trim());
		u.setPrenom(form.getPrenom().trim());
		u.setEmail(email);
		u.setMotDePasse(passwordEncoder.encode(form.getMotDePasse()));
		u.setRole(form.getRole());
		return utilisateurRepository.save(u);
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Enseignant modifierQuota(Long enseignantId, int quota) {
		Enseignant enseignant = chercherEnseignant(enseignantId);
		if (quota < 0 || quota > 20) {
			throw new RegleMetierException("Le quota doit être compris entre 0 et 20");
		}
		long encadres = pfeRepository.countByEncadrantAndAnneeUniversitaire(enseignant, gestionParametres.getAnneeUniversitaire());
		if (quota < encadres) {
			throw new RegleMetierException("Impossible : " + enseignant.getNomComplet() + " encadre déjà " + encadres + " PFE");
		}
		enseignant.setQuotaMax(quota);
		return enseignantRepository.save(enseignant);
	}
}
