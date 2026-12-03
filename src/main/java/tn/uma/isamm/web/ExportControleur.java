package tn.uma.isamm.web;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import tn.uma.isamm.services.ExportCsv;

@Controller
@RequestMapping("/admin/export")
@PreAuthorize("hasRole('ADMINISTRATEUR')")
public class ExportControleur {
	@Autowired
	ExportCsv exportCsv;

	@GetMapping("/affectations")
	public ResponseEntity<byte[]> exporterAffectations() {
		return fichier("affectations.csv", exportCsv.exporterAffectations());
	}

	@GetMapping("/resultats")
	public ResponseEntity<byte[]> exporterResultats() {
		return fichier("resultats.csv", exportCsv.exporterResultats());
	}

	private ResponseEntity<byte[]> fichier(String nom, String contenu) {
		byte[] octets = ("﻿" + contenu).getBytes(StandardCharsets.UTF_8);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nom + "\"")
				.contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
				.body(octets);
	}
}
