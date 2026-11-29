package tn.uma.isamm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.uma.isamm.entities.Role;

@Data
@NoArgsConstructor
public class UtilisateurForm {
	@NotBlank(message = "Le nom est obligatoire")
	private String nom;
	@NotBlank(message = "Le prénom est obligatoire")
	private String prenom;
	@NotBlank(message = "L’email est obligatoire")
	@Email(message = "L’email n’est pas valide")
	private String email;
	@NotBlank(message = "Le mot de passe est obligatoire")
	@Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
	private String motDePasse;
	@NotNull(message = "Le rôle est obligatoire")
	private Role role;
	@NotNull(message = "Le quota est obligatoire")
	@Min(value = 0, message = "Le quota ne peut pas être négatif")
	@Max(value = 20, message = "Le quota ne peut pas dépasser 20")
	private Integer quotaMax = 5;
}
