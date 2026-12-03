package tn.uma.isamm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import tn.uma.isamm.entities.Enseignant;

@Data
@AllArgsConstructor
public class ChargeEnseignant {
	private Enseignant enseignant;
	private long encadres;
	private long placesRestantes;

	public int getPourcentage() {
		if (enseignant.getQuotaMax() == 0) {
			return 100;
		}
		return (int) Math.min(100, encadres * 100 / enseignant.getQuotaMax());
	}
}
