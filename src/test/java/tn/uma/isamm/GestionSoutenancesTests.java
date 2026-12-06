package tn.uma.isamm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.dto.SoutenanceForm;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.Soutenance;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.repositories.EnseignantRepository;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.services.GestionSoutenances;
import tn.uma.isamm.services.RegleMetierException;

@SpringBootTest
@Transactional
@WithMockUser(roles = "ADMINISTRATEUR")
class GestionSoutenancesTests {
	@Autowired
	GestionSoutenances gestionSoutenances;
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	EnseignantRepository enseignantRepository;

	private Pfe pfeAvecStatut(StatutPfe statut) {
		return pfeRepository.findAll().stream().filter(p -> p.getStatut() == statut).findFirst().orElseThrow();
	}

	private Long idEnseignant(String email) {
		return enseignantRepository.findByEmail(email).orElseThrow().getId();
	}

	private SoutenanceForm formulaire(Soutenance existante, LocalTime debut, LocalTime fin, String salle,
			String president, String rapporteur) {
		SoutenanceForm form = new SoutenanceForm();
		form.setDateSoutenance(existante.getDateSoutenance());
		form.setHeureDebut(debut);
		form.setHeureFin(fin);
		form.setSalle(salle);
		form.setPresidentId(idEnseignant(president));
		form.setRapporteurId(idEnseignant(rapporteur));
		return form;
	}

	@Test
	void uneSalleNePeutPasEtreReserveeDeuxFois() {
		Soutenance existante = pfeAvecStatut(StatutPfe.SOUTENANCE_PLANIFIEE).getSoutenance();
		Long pfeId = pfeAvecStatut(StatutPfe.ENCADRE).getId();
		SoutenanceForm form = formulaire(existante, existante.getHeureDebut().plusMinutes(30),
				existante.getHeureFin().plusMinutes(30), existante.getSalle(), "ines.mansouri@isamm.tn",
				"walid.jaziri@isamm.tn");
		RegleMetierException e = assertThrows(RegleMetierException.class,
				() -> gestionSoutenances.planifier(pfeId, form));
		assertTrue(e.getMessage().contains("salle"));
	}

	@Test
	void unEnseignantNePeutPasEtreDansDeuxJurysAuMemeCreneau() {
		Soutenance existante = pfeAvecStatut(StatutPfe.SOUTENANCE_PLANIFIEE).getSoutenance();
		Long pfeId = pfeAvecStatut(StatutPfe.ENCADRE).getId();
		SoutenanceForm form = formulaire(existante, existante.getHeureDebut(), existante.getHeureFin(), "C01",
				"ines.mansouri@isamm.tn", "walid.jaziri@isamm.tn");
		RegleMetierException e = assertThrows(RegleMetierException.class,
				() -> gestionSoutenances.planifier(pfeId, form));
		assertTrue(e.getMessage().contains("déjà membre"));
	}

	@Test
	void unEnseignantNePeutPasAvoirDeuxRoles() {
		Soutenance existante = pfeAvecStatut(StatutPfe.SOUTENANCE_PLANIFIEE).getSoutenance();
		Pfe pfe = pfeAvecStatut(StatutPfe.ENCADRE);
		SoutenanceForm form = formulaire(existante, LocalTime.of(16, 0), LocalTime.of(17, 0), "C01",
				pfe.getEncadrant().getEmail(), "walid.jaziri@isamm.tn");
		RegleMetierException e = assertThrows(RegleMetierException.class,
				() -> gestionSoutenances.planifier(pfe.getId(), form));
		assertTrue(e.getMessage().contains("deux rôles"));
	}

	@Test
	void planificationValideAjouteLEncadrantAuJury() {
		Soutenance existante = pfeAvecStatut(StatutPfe.SOUTENANCE_PLANIFIEE).getSoutenance();
		Pfe pfe = pfeAvecStatut(StatutPfe.ENCADRE);
		SoutenanceForm form = formulaire(existante, LocalTime.of(16, 0), LocalTime.of(17, 0), "C01",
				"ines.mansouri@isamm.tn", "walid.jaziri@isamm.tn");
		Soutenance s = gestionSoutenances.planifier(pfe.getId(), form);
		assertEquals(3, s.getJury().size());
		assertTrue(s.contientMembre(pfe.getEncadrant().getId()));
		assertEquals(StatutPfe.SOUTENANCE_PLANIFIEE, pfe.getStatut());
	}
}
