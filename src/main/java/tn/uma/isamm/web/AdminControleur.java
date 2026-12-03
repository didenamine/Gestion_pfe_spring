package tn.uma.isamm.web;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.uma.isamm.dto.UtilisateurForm;
import tn.uma.isamm.entities.Role;
import tn.uma.isamm.services.GestionParametres;
import tn.uma.isamm.services.GestionSoutenances;
import tn.uma.isamm.services.GestionTableauBord;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMINISTRATEUR')")
public class AdminControleur {
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;
	@Autowired
	GestionTableauBord gestionTableauBord;
	@Autowired
	GestionSoutenances gestionSoutenances;
	@Autowired
	GestionParametres gestionParametres;

	@GetMapping("/tableau-bord")
	public String tableauBord(Model model) {
		model.addAttribute("statuts", gestionTableauBord.compterParStatut());
		model.addAttribute("sansEncadrant", gestionTableauBord.nombreSansEncadrant());
		model.addAttribute("charges", gestionTableauBord.chargeEnseignants());
		model.addAttribute("soutenances", gestionSoutenances.listerSoutenances());
		model.addAttribute("resultatsValides", gestionTableauBord.nombreResultatsValides());
		model.addAttribute("moyenne", gestionTableauBord.moyenneGenerale());
		model.addAttribute("mentions", gestionTableauBord.repartitionMentions());
		return "admin/tableau-bord";
	}

	@GetMapping("/utilisateurs")
	public String utilisateurs(@RequestParam(required = false) Role role, @RequestParam(defaultValue = "0") int page,
			Model model) {
		model.addAttribute("page", gestionUtilisateurs.listerUtilisateurs(role, page));
		model.addAttribute("roleChoisi", role);
		model.addAttribute("roles", Role.values());
		return "admin/utilisateurs";
	}

	@GetMapping("/utilisateurs/nouveau")
	public String nouvelUtilisateur(Model model) {
		model.addAttribute("utilisateurForm", new UtilisateurForm());
		return "admin/utilisateur-form";
	}

	@PostMapping("/utilisateurs/nouveau")
	public String creerUtilisateur(@Valid @ModelAttribute UtilisateurForm utilisateurForm, BindingResult result,
			Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return "admin/utilisateur-form";
		}
		try {
			gestionUtilisateurs.creerUtilisateur(utilisateurForm);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return "admin/utilisateur-form";
		}
		redirectAttributes.addFlashAttribute("message", "Le compte de " + utilisateurForm.getPrenom() + " "
				+ utilisateurForm.getNom() + " a été créé");
		return "redirect:/admin/utilisateurs";
	}

	@PostMapping("/enseignants/{id}/quota")
	public String modifierQuota(@PathVariable Long id, @RequestParam int quota, RedirectAttributes redirectAttributes) {
		try {
			gestionUtilisateurs.modifierQuota(id, quota);
			redirectAttributes.addFlashAttribute("message", "Quota mis à jour");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/utilisateurs?role=ENSEIGNANT";
	}

	@GetMapping("/parametres")
	public String parametres(Model model) {
		model.addAttribute("parametres", gestionParametres.getParametres());
		return "admin/parametres";
	}

	@PostMapping("/parametres")
	public String modifierParametres(@RequestParam String anneeUniversitaire,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateLimite,
			RedirectAttributes redirectAttributes) {
		try {
			gestionParametres.modifier(anneeUniversitaire.trim(), dateLimite);
			redirectAttributes.addFlashAttribute("message", "Paramètres enregistrés");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/parametres";
	}
}
