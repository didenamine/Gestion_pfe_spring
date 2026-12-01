package tn.uma.isamm.web;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.services.GestionEncadrement;
import tn.uma.isamm.services.GestionParametres;
import tn.uma.isamm.services.GestionSoutenances;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
@RequestMapping("/enseignant")
@PreAuthorize("hasRole('ENSEIGNANT')")
public class EnseignantControleur {
	@Autowired
	private GestionUtilisateurs gestionUtilisateurs;
	@Autowired
	private GestionEncadrement gestionEncadrement;
	@Autowired
	private GestionSoutenances gestionSoutenances;
	@Autowired
	private GestionParametres gestionParametres;

	@GetMapping("/tableau-bord")
	public String tableauBord(Principal principal, Model model) {
		Enseignant enseignant = gestionUtilisateurs.chercherEnseignant(principal.getName());
		long encadres = gestionEncadrement.compterEncadres(enseignant);
		model.addAttribute("enseignant", enseignant);
		model.addAttribute("pfes", gestionEncadrement.listerPfesEncadres(enseignant));
		model.addAttribute("participations", gestionSoutenances.participations(enseignant));
		model.addAttribute("encadres", encadres);
		model.addAttribute("placesRestantes", Math.max(0, enseignant.getQuotaMax() - encadres));
		model.addAttribute("parametres", gestionParametres.getParametres());
		model.addAttribute("desistementAutorise", gestionParametres.desistementAutorise());
		return "enseignant/tableau-bord";
	}

	@GetMapping("/sujets")
	public String listerSujetsDisponibles(@RequestParam(defaultValue = "0") int page, Principal principal, Model model) {
		Enseignant enseignant = gestionUtilisateurs.chercherEnseignant(principal.getName());
		long nbEncadres = gestionEncadrement.compterEncadres(enseignant);
		model.addAttribute("enseignant", enseignant);
		model.addAttribute("nbEncadres", nbEncadres);
		model.addAttribute("quotaDisponible", nbEncadres < enseignant.getQuotaMax());
		model.addAttribute("page", gestionEncadrement.listerSujetsDisponibles(page));
		return "enseignant/sujets";
	}

	@PostMapping("/sujets/choisir")
	public String choisirSujet(@RequestParam Long pfeId, Principal principal, RedirectAttributes redirectAttributes) {
		try {
			Enseignant enseignant = gestionUtilisateurs.chercherEnseignant(principal.getName());
			gestionEncadrement.choisirSujet(enseignant.getId(), pfeId);
			redirectAttributes.addFlashAttribute("message", "Vous encadrez désormais ce PFE");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/enseignant/sujets";
	}

	@PostMapping("/sujets/{id}/choisir")
	public String choisirSujetDepuisDetail(@PathVariable Long id, Principal principal,
			RedirectAttributes redirectAttributes) {
		try {
			Enseignant enseignant = gestionUtilisateurs.chercherEnseignant(principal.getName());
			gestionEncadrement.choisirSujet(enseignant.getId(), id);
			redirectAttributes.addFlashAttribute("message", "Vous êtes désormais l'encadrant de ce PFE");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
			return "redirect:/enseignant/sujets";
		}
		return "redirect:/enseignant/tableau-bord";
	}

	@PostMapping("/pfe/{id}/desister")
	public String seDesister(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
		try {
			Enseignant enseignant = gestionUtilisateurs.chercherEnseignant(principal.getName());
			gestionEncadrement.seDesister(enseignant.getId(), id);
			redirectAttributes.addFlashAttribute("message", "Vous vous êtes désisté de l'encadrement de ce PFE");
		} catch (RegleMetierException e) {
			redirectAttributes.addFlashAttribute("erreur", e.getMessage());
		}
		return "redirect:/enseignant/tableau-bord";
	}
}
