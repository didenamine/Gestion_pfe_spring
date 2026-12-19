package tn.uma.isamm.web;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.uma.isamm.dto.InscriptionForm;
import tn.uma.isamm.entities.Filiere;
import tn.uma.isamm.entities.Niveau;
import tn.uma.isamm.entities.Utilisateur;
import tn.uma.isamm.services.GestionUtilisateurs;
import tn.uma.isamm.services.RegleMetierException;

@Controller
public class AccueilControleur {
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;

	@GetMapping("/")
	public String accueil(Principal principal) {
		Utilisateur u = gestionUtilisateurs.chercherParEmail(principal.getName());
		return switch (u.getRole()) {
		case ADMINISTRATEUR -> "redirect:/admin/tableau-bord";
		case ENSEIGNANT -> "redirect:/enseignant/tableau-bord";
		case ETUDIANT -> "redirect:/etudiant/tableau-bord";
		};
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/inscription")
	public String inscription(Model model) {
		model.addAttribute("inscriptionForm", new InscriptionForm());
		return afficherInscription(model);
	}

	@PostMapping("/inscription")
	public String inscrire(@Valid @ModelAttribute InscriptionForm inscriptionForm, BindingResult result, Model model,
			RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return afficherInscription(model);
		}
		try {
			gestionUtilisateurs.inscrireEtudiant(inscriptionForm);
		} catch (RegleMetierException e) {
			model.addAttribute("erreur", e.getMessage());
			return afficherInscription(model);
		}
		redirectAttributes.addFlashAttribute("message", "Inscription réussie, vous pouvez vous connecter");
		return "redirect:/login";
	}

	@RequestMapping("/403")
	public String accesRefuse() {
		return "403";
	}

	private String afficherInscription(Model model) {
		model.addAttribute("filieres", Filiere.values());
		model.addAttribute("niveaux", Niveau.values());
		return "inscription";
	}
}
