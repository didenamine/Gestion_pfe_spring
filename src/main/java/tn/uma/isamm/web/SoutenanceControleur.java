package tn.uma.isamm.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.uma.isamm.dto.SoutenanceForm;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.services.GestionPfe;
import tn.uma.isamm.services.GestionSoutenances;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
public class SoutenanceControleur {
	@Autowired
	GestionSoutenances gestionSoutenances;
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

	private String afficherPlanification(Long pfeId, Model model) {
		Pfe pfe = gestionPfe.chercherPfe(pfeId);
		model.addAttribute("pfe", pfe);
		model.addAttribute("enseignants", gestionUtilisateurs.listerEnseignants().stream()
				.filter(e -> pfe.getEncadrant() == null || !e.getId().equals(pfe.getEncadrant().getId()))
				.toList());
		return "soutenance/form";
	}
}
