package tn.uma.isamm.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Deux chaînes de sécurité :
 * 1. /api/** : API REST sans état, authentifiée par jeton JWT (en-tête Authorization: Bearer).
 * 2. Tout le reste : application Thymeleaf avec formulaire de connexion, session et CSRF.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/** AuthenticationManager (UtilisateurDetailsService + BCrypt), utilisé par AuthApiControleur. */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	@Order(1)
	public SecurityFilterChain apiFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
		http.securityMatcher("/api/**")
				// Pas de cookie de session envoyé automatiquement : le jeton est transmis explicitement,
				// la protection CSRF n'est donc pas nécessaire sur l'API
				.csrf(csrf -> csrf.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/auth/**").permitAll()
						// Les rôles sont vérifiés par @PreAuthorize dans les contrôleurs de l'API
						.anyRequest().authenticated())
				// Sans jeton valide : 401 ; rôle insuffisant : 403
				.exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
				.addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

	@Bean
	@Order(2)
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/login", "/inscription", "/403", "/error", "/css/**", "/js/**").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMINISTRATEUR")
				.requestMatchers("/enseignant/**").hasRole("ENSEIGNANT")
				.requestMatchers("/etudiant/**").hasRole("ETUDIANT")
				.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/login")
						.usernameParameter("email")
						.passwordParameter("motDePasse")
						.defaultSuccessUrl("/", true)
						.permitAll())
				.logout(logout -> logout
						.logoutSuccessUrl("/login?deconnexion")
						.permitAll())
				.exceptionHandling(ex -> ex.accessDeniedPage("/403"));
		return http.build();
	}
}
