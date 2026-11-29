package tn.uma.isamm.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.uma.isamm.entities.Filiere;
import tn.uma.isamm.entities.Niveau;

@Data
@NoArgsConstructor
public class InscriptionForm {
	@NotBlank(message = "Le nom est obligatoire")
	private String nom;
	@NotBlank(message = "Le prénom est obligatoire")
	private String prenom;
	@NotBlank(message = "L’email est obligatoire")
	@Email(message = "L’email n’est pas valide")
	private String email;
	@NotBlank(message = "Le matricule est obligatoire")
	@Pattern(regexp = "[A-Za-z0-9]{4,12}", message = "Le matricule doit contenir entre 4 et 12 caractères alphanumériques")
	private String matricule;
	@NotNull(message = "La filière est obligatoire")
	private Filiere filiere;
	@NotNull(message = "Le niveau est obligatoire")
	private Niveau niveau;
	@NotBlank(message = "Le mot de passe est obligatoire")
	@Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
	private String motDePasse;
	private String confirmation;

	@AssertTrue(message = "Les deux mots de passe ne sont pas identiques")
	public boolean isMotsDePasseIdentiques() {
		return motDePasse != null && motDePasse.equals(confirmation);
	}
}
