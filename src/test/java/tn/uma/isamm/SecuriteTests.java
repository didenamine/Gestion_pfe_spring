package tn.uma.isamm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import tn.uma.isamm.entities.Pfe;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.repositories.PfeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class SecuriteTests {
	@Autowired
	MockMvc mockMvc;
	@Autowired
	PfeRepository pfeRepository;

	private Long idPfe(StatutPfe statut) {
		return pfeRepository.findAll().stream()
				.filter(p -> p.getStatut() == statut)
				.map(Pfe::getId)
				.findFirst()
				.orElseThrow();
	}

	@Test
	void unVisiteurEstRedirigeVersLaConnexion() throws Exception {
		mockMvc.perform(get("/admin/tableau-bord")).andExpect(status().is3xxRedirection());
	}

	@Test
	@WithUserDetails("yassine@isamm.tn")
	void unEtudiantNAccedePasALAdministration() throws Exception {
		mockMvc.perform(get("/admin/tableau-bord")).andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails("yassine@isamm.tn")
	void unEtudiantNeVoitPasLePfeDUnAutre() throws Exception {
		mockMvc.perform(get("/pfe/" + idPfe(StatutPfe.SOUTENU))).andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails("salma@isamm.tn")
	void unEtudiantVoitSonProprePfe() throws Exception {
		mockMvc.perform(get("/pfe/" + idPfe(StatutPfe.SOUTENANCE_PLANIFIEE))).andExpect(status().isOk());
	}

	@Test
	@WithUserDetails("walid.jaziri@isamm.tn")
	void unEnseignantHorsJuryNeVoitPasLePfe() throws Exception {
		mockMvc.perform(get("/pfe/" + idPfe(StatutPfe.SOUTENANCE_PLANIFIEE))).andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails("admin@isamm.tn")
	void lAdministrateurAccedeAuTableauDeBord() throws Exception {
		mockMvc.perform(get("/admin/tableau-bord")).andExpect(status().isOk());
	}
}
