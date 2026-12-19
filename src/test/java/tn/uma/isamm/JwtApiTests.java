package tn.uma.isamm;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class JwtApiTests {
	@Autowired
	MockMvc mockMvc;

	private String jeton(String email, String motDePasse) throws Exception {
		String reponse = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + motDePasse + "\"}"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(reponse);
		m.find();
		return "Bearer " + m.group(1);
	}

	@Test
	void mauvaisIdentifiantsRenvoient401() throws Exception {
		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"admin@isamm.tn\",\"motDePasse\":\"faux\"}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void sansJetonLApiRenvoie401() throws Exception {
		mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void unJetonFalsifieEstRefuse() throws Exception {
		String jeton = jeton("admin@isamm.tn", "admin123");
		mockMvc.perform(get("/api/me").header("Authorization", jeton.substring(0, jeton.length() - 3) + "abc"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void leJetonPorteLIdentiteEtLeRole() throws Exception {
		mockMvc.perform(get("/api/me").header("Authorization", jeton("sami.trabelsi@isamm.tn", "123456")))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("ROLE_ENSEIGNANT")));
	}

	@Test
	void lesRolesSontVerifiesParPreAuthorize() throws Exception {
		String etudiant = jeton("yassine@isamm.tn", "123456");
		mockMvc.perform(get("/api/etudiant/pfe").header("Authorization", etudiant)).andExpect(status().isOk());
		mockMvc.perform(get("/api/admin/pfes").header("Authorization", etudiant)).andExpect(status().isForbidden());
		mockMvc.perform(get("/api/enseignant/pfes").header("Authorization", etudiant)).andExpect(status().isForbidden());

		String admin = jeton("admin@isamm.tn", "admin123");
		mockMvc.perform(get("/api/admin/pfes").header("Authorization", admin)).andExpect(status().isOk());
	}

	@Test
	void leJetonNOuvrePasLApplicationWeb() throws Exception {
		mockMvc.perform(get("/admin/tableau-bord").header("Authorization", jeton("admin@isamm.tn", "admin123")))
				.andExpect(status().is3xxRedirection());
	}
}
