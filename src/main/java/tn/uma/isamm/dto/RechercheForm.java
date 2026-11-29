package tn.uma.isamm.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import tn.uma.isamm.entities.Filiere;
import tn.uma.isamm.entities.StatutPfe;

@Data
@NoArgsConstructor
public class RechercheForm {
	private StatutPfe statut;
	private Filiere filiere;
	private String entreprise;
	private Long encadrantId;
	private String annee;
	private int page = 0;
	private int taille = 5;
	private String tri = "dateDepot";
	private String sens = "desc";
}
