package tn.uma.isamm.web;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.uma.isamm.dto.SujetForm;
import tn.uma.isamm.entities.Etudiant;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.services.GestionPfe;
import tn.uma.isamm.services.GestionResultats;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
@RequestMapping("/etudiant")
@PreAuthorize("hasRole('ETUDIANT')")
public class EtudiantControleur {
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;
	@Autowired
	GestionPfe gestionPfe;
	@Autowired
	GestionResultats gestionResultats;

	@GetMapping("/tableau-bord")
	public String tableauBord(Principal principal, Model model) {
		Etudiant etudiant = gestionUtilisateurs.chercherEtudiant(principal.getName());
		Pfe pfe = etudiant.getPfe();
		model.addAttribute("etudiant", etudiant);
		model.addAttribute("pfe", pfe);
		model.addAttribute("invitations", gestionPfe.invitationsEnAttente(etudiant));
		if (pfe != null && pfe.getSoutenance() != null) {
			model.addAttribute("resultat", gestionResultats.consulter(etudiant, pfe));
		}
		return "etudiant/tableau-bord";
	}

	@GetMapping("/sujet")
	public String formulaireSujet(Principal principal, Model model, RedirectAttributes redirectAttributes) {
		Etudiant etudiant = gestionUtilisateurs.chercherEtudiant(principal.getName());
		Pfe pfe = etudiant.getPfe();
		if (pfe != null && pfe.getStatut() != StatutPfe.DEPOSE) {
			redirectAttributes.addFlashAttribute("erreur", "Votre sujet est validé, il ne peut plus être modifié");
			return "redirect:/etudiant/tableau-bord";
		}
		model.addAttribute("sujetForm", pfe == null ? new SujetForm() : new SujetForm(pfe));
		return afficherFormulaire(etudiant, model);
	}

	@PostMapping("/sujet")
	public String enregistrerSujet(@Valid @ModelAttribute SujetForm sujetForm, BindingResult result, Principal principal,
			Model model, RedirectAttributes redirectAttributes) {
		Etudiant etudiant = gestionUtilisateurs.chercherEtudiant(principal.getName());
		if (result.hasErrors()) {
			return afficherFormulaire(etudiant, model);
		}
		try {
			if (etudiant.getPfe() == null) {
				gestionPfe.deposerSujet(etudiant, sujetForm);
				redirectAttributes.addFlashAttribute("message", "Votre sujet a été déposé avec succès");
			} else {
				gestionPfe.modifierSujet(etudiant, sujetForm);
				redirectAttributes.addFlashAttribute("message", "Votre sujet a été modifié");
			}
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return afficherFormulaire(gestionUtilisateurs.chercherEtudiant(principal.getName()), model);
		}
		return "redirect:/etudiant/tableau-bord";
	}

	@PostMapping("/sujet/supprimer")
	public String supprimerSujet(Principal principal, RedirectAttributes redirectAttributes) {
		try {
			gestionPfe.supprimerSujet(gestionUtilisateurs.chercherEtudiant(principal.getName()));
			redirectAttributes.addFlashAttribute("message", "Votre sujet a été supprimé");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/etudiant/tableau-bord";
	}

	@PostMapping("/invitations/{id}/confirmer")
	public String confirmerBinome(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
		try {
			gestionPfe.confirmerBinome(gestionUtilisateurs.chercherEtudiant(principal.getName()), id);
			redirectAttributes.addFlashAttribute("message", "Vous avez rejoint ce PFE en tant que binôme");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/etudiant/tableau-bord";
	}

	@PostMapping("/invitations/{id}/refuser")
	public String refuserBinome(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
		try {
			gestionPfe.refuserBinome(gestionUtilisateurs.chercherEtudiant(principal.getName()), id);
			redirectAttributes.addFlashAttribute("message", "Invitation refusée");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/etudiant/tableau-bord";
	}

	private String afficherFormulaire(Etudiant etudiant, Model model) {
		model.addAttribute("etudiant", etudiant);
		model.addAttribute("pfe", etudiant.getPfe());
		return "etudiant/sujet-form";
	}
}
