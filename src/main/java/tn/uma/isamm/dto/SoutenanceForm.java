package tn.uma.isamm.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SoutenanceForm {
	@NotNull(message = "La date est obligatoire")
	@FutureOrPresent(message = "La date de soutenance ne peut pas être dans le passé")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dateSoutenance;
	@NotNull(message = "L’heure de début est obligatoire")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime heureDebut;
	@NotNull(message = "L’heure de fin est obligatoire")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime heureFin;
	@NotBlank(message = "La salle est obligatoire")
	private String salle;
	@NotNull(message = "Le président du jury est obligatoire")
	private Long presidentId;
	@NotNull(message = "Le rapporteur est obligatoire")
	private Long rapporteurId;
	private Long membreId;

	@AssertTrue(message = "L’heure de fin doit être après l’heure de début")
	public boolean isHorairesCoherents() {
		return heureDebut == null || heureFin == null || heureFin.isAfter(heureDebut);
	}
}
