package tn.uma.isamm.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.uma.isamm.entities.Mention;
import tn.uma.isamm.entities.Resultat;

@Data
@NoArgsConstructor
public class ResultatForm {
	@NotNull(message = "La note est obligatoire")
	@DecimalMin(value = "0.0", message = "La note doit être comprise entre 0 et 20")
	@DecimalMax(value = "20.0", message = "La note doit être comprise entre 0 et 20")
	private Double note;
	@NotNull(message = "La mention est obligatoire")
	private Mention mention;
	@Size(max = 1000, message = "Les remarques ne doivent pas dépasser 1000 caractères")
	private String remarques;

	public ResultatForm(Resultat resultat) {
		this.note = resultat.getNote();
		this.mention = resultat.getMention();
		this.remarques = resultat.getRemarques();
	}
}
