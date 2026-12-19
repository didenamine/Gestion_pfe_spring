package tn.uma.isamm.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lit l'en-tête "Authorization: Bearer <jeton>" de chaque requête /api/** et, si le jeton est valide,
 * authentifie l'utilisateur pour la durée de la requête (aucune session).
 * Volontairement non annoté @Component : il est ajouté uniquement à la chaîne de sécurité de l'API.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	public JwtAuthFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String entete = request.getHeader("Authorization");
		if (entete != null && entete.startsWith("Bearer ")) {
			try {
				Claims claims = jwtService.lire(entete.substring(7));
				List<?> roles = claims.get("roles", List.class);
				List<SimpleGrantedAuthority> autorites = roles == null ? List.of()
						: roles.stream().map(r -> new SimpleGrantedAuthority(r.toString())).toList();
				SecurityContextHolder.getContext().setAuthentication(
						new UsernamePasswordAuthenticationToken(claims.getSubject(), null, autorites));
			} catch (JwtException | IllegalArgumentException e) {
				// Jeton invalide ou expiré : la requête reste anonyme et l'API répondra 401
				logger.debug("Jeton JWT rejeté : " + e.getMessage());
			}
		}
		chain.doFilter(request, response);
	}
}
