package tn.uma.isamm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.uma.isamm.entities.Pfe;

@Data
@NoArgsConstructor
public class SujetForm {
	@NotBlank(message = "Le titre est obligatoire")
	@Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
	private String titre;
	@NotBlank(message = "La description est obligatoire")
	@Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
	private String description;
	@NotBlank(message = "Les technologies sont obligatoires")
	private String technologies;
	@NotBlank(message = "L’entreprise d’accueil est obligatoire")
	private String entreprise;
	private String encadrantProfessionnel;
	private String matriculeBinome;

	public SujetForm(Pfe pfe) {
		this.titre = pfe.getTitre();
		this.description = pfe.getDescription();
		this.technologies = pfe.getTechnologies();
		this.entreprise = pfe.getEntreprise();
		this.encadrantProfessionnel = pfe.getEncadrantProfessionnel();
		if (pfe.getBinomeInvite() != null) {
			this.matriculeBinome = pfe.getBinomeInvite().getMatricule();
		}
	}
}
