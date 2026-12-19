package tn.uma.isamm.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Création et vérification des jetons JWT de l'API REST (HEADER.PAYLOAD.SIGNATURE, signés en HS256).
 * Le payload est seulement encodé en Base64 : il ne contient que l'email et les rôles.
 */
@Service
public class JwtService {

	private final SecretKey key;
	private final long expirationMs;

	public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;
	}

	public String genererJeton(Authentication authentication) {
		List<String> roles = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.filter(a -> a.startsWith("ROLE_"))
				.toList();
		Date maintenant = new Date();
		return Jwts.builder()
				.subject(authentication.getName())
				.claim("roles", roles)
				.issuedAt(maintenant)
				.expiration(new Date(maintenant.getTime() + expirationMs))
				.signWith(key)
				.compact();
	}

	public long getExpirationMs() {
		return expirationMs;
	}

	/** Vérifie la signature et l'expiration ; lève une JwtException si le jeton est invalide. */
	public Claims lire(String jeton) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(jeton)
				.getPayload();
	}
}
