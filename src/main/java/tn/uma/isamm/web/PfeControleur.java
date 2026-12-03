package tn.uma.isamm.web;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.uma.isamm.dto.RechercheForm;
import tn.uma.isamm.entities.Filiere;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.entities.Utilisateur;
import tn.uma.isamm.services.GestionPfe;
import tn.uma.isamm.services.GestionResultats;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
public class PfeControleur {
	@Autowired
	GestionPfe gestionPfe;
	@Autowired
	GestionResultats gestionResultats;
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;

	@GetMapping("/admin/pfe")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String rechercher(@ModelAttribute("recherche") RechercheForm recherche, Model model) {
		model.addAttribute("page", gestionPfe.rechercher(recherche));
		model.addAttribute("statuts", StatutPfe.values());
		model.addAttribute("filieres", Filiere.values());
		model.addAttribute("enseignants", gestionUtilisateurs.listerEnseignants());
		model.addAttribute("annees", gestionPfe.listerAnnees());
		return "pfe/recherche";
	}

	@PostMapping("/admin/pfe/{id}/valider")
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public String valider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			gestionPfe.validerSujet(id);
			redirectAttributes.addFlashAttribute("message", "Le sujet a été validé");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/pfe/" + id;
	}

	@GetMapping("/pfe/{id}")
	public String details(@PathVariable Long id, Principal principal, Model model) {
		Utilisateur utilisateur = gestionUtilisateurs.chercherParEmail(principal.getName());
		Pfe pfe = gestionPfe.consulterPfe(id, utilisateur);
		model.addAttribute("pfe", pfe);
		if (gestionResultats.peutConsulter(utilisateur, pfe)) {
			model.addAttribute("accesResultat", true);
			model.addAttribute("resultat", gestionResultats.consulter(utilisateur, pfe));
		}
		return "pfe/details";
	}
}
