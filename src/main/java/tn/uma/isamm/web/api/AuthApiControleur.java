package tn.uma.isamm.web.api;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.uma.isamm.security.JwtService;

/**
 * POST /api/auth/login : reçoit {"email": "...", "motDePasse": "..."} et renvoie {"token": "..."}.
 * Le client renvoie ensuite ce jeton dans l'en-tête Authorization: Bearer à chaque appel de l'API.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiControleur {

	public record ConnexionRequete(String email, String motDePasse) {
	}

	@Autowired
	AuthenticationManager authenticationManager;
	@Autowired
	JwtService jwtService;

	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> connexion(@RequestBody ConnexionRequete requete) {
		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(requete.email(), requete.motDePasse()));
			return ResponseEntity.ok(Map.of(
					"token", jwtService.genererJeton(authentication),
					"type", "Bearer",
					"expireDansMs", jwtService.getExpirationMs()));
		} catch (AuthenticationException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("erreur", "Identifiants incorrects"));
		}
	}
}
