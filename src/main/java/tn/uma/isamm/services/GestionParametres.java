package tn.uma.isamm.services;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import tn.uma.isamm.entities.Parametre;
import tn.uma.isamm.repositories.ParametreRepository;

@Service
public class GestionParametres {
	@Autowired
	ParametreRepository parametreRepository;

	public Parametre getParametres() {
		return parametreRepository.findById(1L)
				.orElseGet(() -> parametreRepository.save(new Parametre(1L, anneeCourante(), LocalDate.now().plusMonths(2))));
	}

	public String getAnneeUniversitaire() {
		return getParametres().getAnneeUniversitaire();
	}

	public boolean desistementAutorise() {
		return !LocalDate.now().isAfter(getParametres().getDateLimiteDesistement());
	}

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Parametre modifier(String anneeUniversitaire, LocalDate dateLimite) {
		if (anneeUniversitaire == null || !anneeUniversitaire.matches("\\d{4}-\\d{4}")) {
			throw new RegleMetierException("L'année universitaire doit être au format 2026-2027");
		}
		int debut = Integer.parseInt(anneeUniversitaire.substring(0, 4));
		int fin = Integer.parseInt(anneeUniversitaire.substring(5));
		if (fin != debut + 1) {
			throw new RegleMetierException("L'année universitaire n'est pas cohérente");
		}
		if (dateLimite == null) {
			throw new RegleMetierException("La date limite de désistement est obligatoire");
		}
		Parametre p = getParametres();
		p.setAnneeUniversitaire(anneeUniversitaire);
		p.setDateLimiteDesistement(dateLimite);
		return parametreRepository.save(p);
	}

	private String anneeCourante() {
		LocalDate aujourdhui = LocalDate.now();
		int debut = aujourdhui.getMonthValue() >= 9 ? aujourdhui.getYear() : aujourdhui.getYear() - 1;
		return debut + "-" + (debut + 1);
	}
}
