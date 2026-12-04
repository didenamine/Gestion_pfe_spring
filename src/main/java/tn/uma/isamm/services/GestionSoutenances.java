package tn.uma.isamm.services;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.dto.SoutenanceForm;
import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.entities.MembreJury;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.RoleJury;
import tn.uma.isamm.entities.Soutenance;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.repositories.MembreJuryRepository;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.repositories.SoutenanceRepository;

@Service
public class GestionSoutenances {
	@Autowired
	SoutenanceRepository soutenanceRepository;
	@Autowired
	MembreJuryRepository membreJuryRepository;
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	GestionPfe gestionPfe;
	@Autowired
	GestionUtilisateurs gestionUtilisateurs;
	@Autowired
	GestionNotifications gestionNotifications;

	public Soutenance chercherSoutenance(Long id) {
		return soutenanceRepository.findById(id)
				.orElseThrow(() -> new RegleMetierException("Soutenance introuvable"));
	}

	public List<Soutenance> listerSoutenances() {
		return soutenanceRepository.findAllByOrderByDateSoutenanceAscHeureDebutAsc();
	}

	public List<Pfe> pfesNonPlanifies() {
		return pfeRepository.findByStatutOrderByDateDepotAsc(StatutPfe.ENCADRE);
	}

	public List<MembreJury> participations(Enseignant enseignant) {
		return membreJuryRepository.findByEnseignantOrderBySoutenanceDateSoutenanceAsc(enseignant);
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Soutenance planifier(Long pfeId, SoutenanceForm form) {
		Pfe pfe = gestionPfe.chercherPfe(pfeId);
		if (pfe.getStatut() != StatutPfe.ENCADRE) {
			throw new RegleMetierException("Seul un PFE encadré peut être planifié");
		}
		if (!form.getHeureFin().isAfter(form.getHeureDebut())) {
			throw new RegleMetierException("L'heure de fin doit être après l'heure de début");
		}
		if (form.getDateSoutenance().getDayOfWeek() == DayOfWeek.SUNDAY) {
			throw new RegleMetierException("Aucune soutenance ne peut être planifiée un dimanche");
		}
		Enseignant encadrant = pfe.getEncadrant();
		Enseignant president = gestionUtilisateurs.chercherEnseignant(form.getPresidentId());
		Enseignant rapporteur = gestionUtilisateurs.chercherEnseignant(form.getRapporteurId());
		Enseignant membre = form.getMembreId() == null ? null : gestionUtilisateurs.chercherEnseignant(form.getMembreId());
		verifierComposition(encadrant, president, rapporteur, membre);

		Soutenance s = new Soutenance();
		s.setPfe(pfe);
		s.setDateSoutenance(form.getDateSoutenance());
		s.setHeureDebut(form.getHeureDebut());
		s.setHeureFin(form.getHeureFin());
		s.setSalle(form.getSalle().trim().toUpperCase());
		s.ajouterMembre(encadrant, RoleJury.ENCADRANT);
		s.ajouterMembre(president, RoleJury.PRESIDENT);
		s.ajouterMembre(rapporteur, RoleJury.RAPPORTEUR);
		if (membre != null) {
			s.ajouterMembre(membre, RoleJury.MEMBRE);
		}
		verifierConflits(s);

		gestionPfe.changerStatut(pfe, StatutPfe.SOUTENANCE_PLANIFIEE);
		pfe.setSoutenance(s);
		soutenanceRepository.save(s);
		pfeRepository.save(pfe);
		gestionNotifications.convocation(s);
		return s;
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public void annuler(Long soutenanceId) {
		Soutenance s = chercherSoutenance(soutenanceId);
		if (s.getResultat() != null && s.getResultat().isValide()) {
			throw new RegleMetierException("Impossible d'annuler une soutenance dont le résultat est validé");
		}
		Pfe pfe = s.getPfe();
		gestionPfe.changerStatut(pfe, StatutPfe.ENCADRE);
		pfe.setSoutenance(null);
		pfeRepository.save(pfe);
		soutenanceRepository.delete(s);
	}

	public void verifierComposition(Enseignant encadrant, Enseignant president, Enseignant rapporteur, Enseignant membre) {
		if (encadrant == null) {
			throw new RegleMetierException("Le PFE doit avoir un encadrant avant la planification");
		}
		List<Enseignant> jury = new ArrayList<>(List.of(encadrant, president, rapporteur));
		if (membre != null) {
			jury.add(membre);
		}
		Set<Long> ids = new HashSet<>();
		for (Enseignant e : jury) {
			if (!ids.add(e.getId())) {
				throw new RegleMetierException(e.getNomComplet() + " ne peut pas occuper deux rôles dans le même jury");
			}
		}
	}

	public void verifierConflits(Soutenance s) {
		long conflitsSalle = soutenanceRepository.compterConflitsSalle(s.getSalle(), s.getDateSoutenance(),
				s.getHeureDebut(), s.getHeureFin());
		if (conflitsSalle > 0) {
			throw new RegleMetierException("La salle " + s.getSalle() + " est déjà réservée sur ce créneau");
		}
		for (MembreJury m : s.getJury()) {
			long conflits = membreJuryRepository.compterConflitsEnseignant(m.getEnseignant().getId(),
					s.getDateSoutenance(), s.getHeureDebut(), s.getHeureFin());
			if (conflits > 0) {
				throw new RegleMetierException(m.getEnseignant().getNomComplet()
						+ " est déjà membre d'un autre jury sur ce créneau");
			}
		}
	}

	public LocalDate debutSemaine(LocalDate date) {
		return date.with(DayOfWeek.MONDAY);
	}

	public Map<LocalDate, List<Soutenance>> planningSemaine(LocalDate lundi) {
		Map<LocalDate, List<Soutenance>> planning = new LinkedHashMap<>();
		for (int i = 0; i < 6; i++) {
			planning.put(lundi.plusDays(i), new ArrayList<>());
		}
		for (Soutenance s : soutenanceRepository.findByDateSoutenanceBetweenOrderByDateSoutenanceAscHeureDebutAsc(lundi,
				lundi.plusDays(5))) {
			planning.get(s.getDateSoutenance()).add(s);
		}
		return planning;
	}
}
