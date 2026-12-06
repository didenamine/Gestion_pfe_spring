package tn.uma.isamm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.repositories.EnseignantRepository;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.services.GestionEncadrement;
import tn.uma.isamm.services.RegleMetierException;

@SpringBootTest
@Transactional
@WithMockUser(roles = "ENSEIGNANT")
class GestionEncadrementTests {
	@Autowired
	GestionEncadrement gestionEncadrement;
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	EnseignantRepository enseignantRepository;

	private Pfe sujetDisponible() {
		return pfeRepository.findAll().stream()
				.filter(p -> p.getStatut() == StatutPfe.VALIDE && p.getEncadrant() == null)
				.findFirst()
				.orElseThrow();
	}

	private Enseignant enseignant(String email) {
		return enseignantRepository.findByEmail(email).orElseThrow();
	}

	@Test
	void choisirSujetPasseLePfeAEncadre() {
		Enseignant haddad = enseignant("nizar.haddad@isamm.tn");
		Long pfeId = sujetDisponible().getId();
		gestionEncadrement.choisirSujet(haddad.getId(), pfeId);
		Pfe pfe = pfeRepository.findById(pfeId).orElseThrow();
		assertEquals(StatutPfe.ENCADRE, pfe.getStatut());
		assertEquals(haddad.getId(), pfe.getEncadrant().getId());
	}

	@Test
	void unSujetNaQuUnSeulEncadrant() {
		Long id = sujetDisponible().getId();
		gestionEncadrement.choisirSujet(enseignant("nizar.haddad@isamm.tn").getId(), id);
		Enseignant trabelsi = enseignant("sami.trabelsi@isamm.tn");
		assertThrows(RegleMetierException.class, () -> gestionEncadrement.choisirSujet(trabelsi.getId(), id));
	}

	@Test
	void leQuotaNePeutPasEtreDepasse() {
		Enseignant haddad = enseignant("nizar.haddad@isamm.tn");
		haddad.setQuotaMax(0);
		enseignantRepository.saveAndFlush(haddad);
		Long id = sujetDisponible().getId();
		RegleMetierException e = assertThrows(RegleMetierException.class,
				() -> gestionEncadrement.choisirSujet(haddad.getId(), id));
		assertTrue(e.getMessage().contains("quota"));
	}

	@Test
	void seDesisterRemetLeSujetDisponible() {
		Enseignant haddad = enseignant("nizar.haddad@isamm.tn");
		Long id = sujetDisponible().getId();
		gestionEncadrement.choisirSujet(haddad.getId(), id);
		gestionEncadrement.seDesister(haddad.getId(), id);
		Pfe pfe = pfeRepository.findById(id).orElseThrow();
		assertEquals(StatutPfe.VALIDE, pfe.getStatut());
		assertNull(pfe.getEncadrant());
	}
}
