package tn.uma.isamm.entities;

public enum StatutPfe {
	DEPOSE("Déposé"),
	VALIDE("Validé"),
	ENCADRE("Encadré"),
	SOUTENANCE_PLANIFIEE("Soutenance planifiée"),
	SOUTENU("Soutenu");

	private final String libelle;

	StatutPfe(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

	public boolean peutPasserA(StatutPfe cible) {
		return switch (this) {
		case DEPOSE -> cible == VALIDE;
		case VALIDE -> cible == ENCADRE;
		case ENCADRE -> cible == VALIDE || cible == SOUTENANCE_PLANIFIEE;
		case SOUTENANCE_PLANIFIEE -> cible == ENCADRE || cible == SOUTENU;
		case SOUTENU -> false;
		};
	}
}
