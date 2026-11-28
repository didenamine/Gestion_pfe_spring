package tn.uma.isamm.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Parametre {
	@Id
	private Long id;
	private String anneeUniversitaire;
	private LocalDate dateLimiteDesistement;
}
