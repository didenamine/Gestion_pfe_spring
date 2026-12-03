package tn.uma.isamm.services;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import tn.uma.isamm.dto.ChargeEnseignant;
import tn.uma.isamm.entities.Enseignant;
import tn.uma.isamm.entities.Mention;
import tn.uma.isamm.entities.StatutPfe;
import tn.uma.isamm.repositories.EnseignantRepository;
import tn.uma.isamm.repositories.PfeRepository;
import tn.uma.isamm.repositories.ResultatRepository;

@Service
public class GestionTableauBord {
	@Autowired
	PfeRepository pfeRepository;
	@Autowired
	EnseignantRepository enseignantRepository;
	@Autowired
	ResultatRepository resultatRepository;
	@Autowired
	GestionEncadrement gestionEncadrement;

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public Map<StatutPfe, Long> compterParStatut() {
		Map<StatutPfe, Long> compteurs = new LinkedHashMap<>();
		for (StatutPfe statut : StatutPfe.values()) {
			compteurs.put(statut, pfeRepository.countByStatut(statut));
		}
		return compteurs;
	}

	public long nombreSansEncadrant() {
		return pfeRepository.countByEncadrantIsNull();
	}

	public long nombreResultatsValides() {
		return resultatRepository.countByValideTrue();
	}

	public Double moyenneGenerale() {
		return resultatRepository.calculerMoyenne();
	}

	@PreAuthorize("hasRole('ADMINISTRATEUR')")
	public List<ChargeEnseignant> chargeEnseignants() {
		List<ChargeEnseignant> charges = new ArrayList<>();
		for (Enseignant e : enseignantRepository.findAllByOrderByNomAsc()) {
			long encadres = gestionEncadrement.compterEncadres(e);
			long placesRestantes = Math.max(0, e.getQuotaMax() - encadres);
			charges.add(new ChargeEnseignant(e, encadres, placesRestantes));
		}
		return charges;
	}

	public Map<String, Long> repartitionMentions() {
		Map<String, Long> repartition = new LinkedHashMap<>();
		for (Mention m : Mention.values()) {
			repartition.put(m.getLibelle(), 0L);
		}
		for (Object[] ligne : resultatRepository.compterParMention()) {
			repartition.put(((Mention) ligne[0]).getLibelle(), (Long) ligne[1]);
		}
		return repartition;
	}
}
