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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.uma.isamm.dto.ResultatForm;
import tn.uma.isamm.dto.SoutenanceForm;
import tn.uma.isamm.entities.Mention;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Soutenance;
import tn.uma.isamm.services.GestionPfe;
import tn.uma.isamm.services.GestionResultats;
import tn.uma.isamm.services.GestionSoutenances;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
public class SoutenanceControleur {
	@Autowired
	GestionSoutenances gestionSoutenances;
	@Autowired
	GestionResultats gestionResultats;
	@Autowired
	GestionPfe gestionPfe;
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;

	@GetMapping("/admin/soutenances")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String liste(Model model) {
		model.addAttribute("soutenances", gestionSoutenances.listerSoutenances());
		model.addAttribute("nonPlanifies", gestionSoutenances.pfesNonPlanifies());
		return "soutenance/liste";
	}

	@GetMapping("/admin/soutenances/planifier/{pfeId}")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String formulairePlanification(@PathVariable Long pfeId, Model model) {
		model.addAttribute("soutenanceForm", new SoutenanceForm());
		return afficherPlanification(pfeId, model);
	}

	@PostMapping("/admin/soutenances/planifier/{pfeId}")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String planifier(@PathVariable Long pfeId, @Valid @ModelAttribute SoutenanceForm soutenanceForm,
			BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return afficherPlanification(pfeId, model);
		}
		try {
			gestionSoutenances.planifier(pfeId, soutenanceForm);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return afficherPlanification(pfeId, model);
		}
		redirectAttributes.addFlashAttribute("message", "La soutenance a été planifiée et les convocations envoyées");
		return "redirect:/admin/soutenances";
	}

	@PostMapping("/admin/soutenances/{id}/annuler")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String annuler(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			gestionSoutenances.annuler(id);
			redirectAttributes.addFlashAttribute("message", "La soutenance a été annulée");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/soutenances";
	}

	@GetMapping("/admin/soutenances/{id}/resultat")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String formulaireResultat(@PathVariable Long id, Model model) {
		Soutenance s = gestionSoutenances.chercherSoutenance(id);
		model.addAttribute("resultatForm", s.getResultat() == null ? new ResultatForm() : new ResultatForm(s.getResultat()));
		return afficherResultat(s, model);
	}

	@PostMapping("/admin/soutenances/{id}/resultat")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String enregistrerResultat(@PathVariable Long id, @Valid @ModelAttribute ResultatForm resultatForm,
			BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return afficherResultat(gestionSoutenances.chercherSoutenance(id), model);
		}
		try {
			gestionResultats.enregistrer(id, resultatForm);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return afficherResultat(gestionSoutenances.chercherSoutenance(id), model);
		}
		redirectAttributes.addFlashAttribute("message", "Résultat enregistré, pensez à le valider pour le publier");
		return "redirect:/admin/soutenances/" + id + "/resultat";
	}

	@PostMapping("/admin/soutenances/{id}/resultat/valider")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String validerResultat(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			gestionResultats.valider(id);
			redirectAttributes.addFlashAttribute("message", "Résultat validé : le PFE est maintenant soutenu");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/admin/soutenances/" + id + "/resultat";
	}

	@GetMapping("/soutenances/calendrier")
	@PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'ENSEIGNANT')")
	public String calendrier(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			Model model) {
		LocalDate lundi = gestionSoutenances.debutSemaine(date == null ? LocalDate.now() : date);
		model.addAttribute("lundi", lundi);
		model.addAttribute("planning", gestionSoutenances.planningSemaine(lundi));
		model.addAttribute("semainePrecedente", lundi.minusWeeks(1));
		model.addAttribute("semaineSuivante", lundi.plusWeeks(1));
		return "soutenance/calendrier";
	}

	private String afficherPlanification(Long pfeId, Model model) {
		Pfe pfe = gestionPfe.chercherPfe(pfeId);
		model.addAttribute("pfe", pfe);
		model.addAttribute("enseignants", gestionUtilisateurs.listerEnseignants().stream()
				.filter(e -> pfe.getEncadrant() == null || !e.getId().equals(pfe.getEncadrant().getId()))
				.toList());
		return "soutenance/form";
	}

	private String afficherResultat(Soutenance s, Model model) {
		model.addAttribute("soutenance", s);
		model.addAttribute("mentions", Mention.values());
		return "soutenance/resultat-form";
	}
}
