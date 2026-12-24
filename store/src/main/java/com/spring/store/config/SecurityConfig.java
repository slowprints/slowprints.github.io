package com.spring.store.config;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity  http) throws Exception {
		return http
			// disabled so API clients can POST/PUT/DELETE without a CSRF token
			.csrf(csrf -> csrf.disable())
			// let the React front end (store-front) call this API; uses corsConfigurationSource() below
			.cors(Customizer.withDefaults())
			// the H2 console renders inside frames from this same site
			.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
			.authorizeHttpRequests(auth -> auth
				// Spring's error response (e.g. the 401 for a wrong password). Must be open: otherwise a
				// failed login is forwarded here, redirected to /login, fails again... in a loop.
				.requestMatchers("/error").permitAll()
				// keep-awake check for the uptime pinger (no data, no database)
				.requestMatchers(HttpMethod.GET, "/ping").permitAll()
				// store info texts for the website's Info page (public)
				.requestMatchers(HttpMethod.GET, "/info").permitAll()
				// H2 database console (dev only): logged-in USER only
				.requestMatchers("/h2-console/**").hasRole("USER")
				// Items, ItemLines, ItemPhotos, in-stock colors & Gallery links: READ for USER + GUEST
				.requestMatchers(HttpMethod.GET, "/item", "/item/**",
												 "/itemline", "/itemline/**",
												 "/itemphoto", "/itemphoto/**",
												 "/colors",
												 "/instagram", "/youtube").hasAnyRole("USER", "GUEST")
				// Items, ItemLines & ItemPhotos: WRITE for USER only
				.requestMatchers(HttpMethod.POST,   "/item", "/itemline", "/itemphoto").hasRole("USER")
				.requestMatchers(HttpMethod.PUT,    "/item/**", "/itemline/**", "/itemphoto/**").hasRole("USER")
				.requestMatchers(HttpMethod.DELETE, "/item/**", "/itemline/**", "/itemphoto/**").hasRole("USER")

				// Orders & OrderItemLines: GUEST may READ and CREATE
				.requestMatchers(HttpMethod.GET,  "/orders", "/orders/**",
												  "/orderitemlines", "/orderitemlines/**").hasAnyRole("USER", "GUEST")
				.requestMatchers(HttpMethod.POST, "/orders", "/orderitemlines").hasAnyRole("USER", "GUEST")
				// Orders & OrderItemLines: UPDATE/DELETE for USER only
				.requestMatchers(HttpMethod.PUT,    "/orders/**", "/orderitemlines/**").hasRole("USER")
				.requestMatchers(HttpMethod.DELETE, "/orders/**", "/orderitemlines/**").hasRole("USER")

				// Checkout (creates customer + order + order lines in one go): USER + GUEST
				.requestMatchers(HttpMethod.POST, "/checkout").hasAnyRole("USER", "GUEST")
				// Customer records hold personal info: USER only
				.requestMatchers(HttpMethod.GET, "/customers", "/customers/**").hasRole("USER")

				// Admin pages (order list with customer emails + totals): USER only
				.requestMatchers("/admin/**").hasRole("USER")
				// Customers look up their own order with email + order number: USER + GUEST
				.requestMatchers(HttpMethod.POST, "/orders/lookup").hasAnyRole("USER", "GUEST")
				// Front-end login check: who am I, which roles do I have
				.requestMatchers(HttpMethod.GET, "/auth/me").authenticated()

				// Discount rules: READ rules + order breakdown for USER + GUEST
				.requestMatchers(HttpMethod.GET,    "/discountrules", "/discountrules/**",
													"/discount/**").hasAnyRole("USER", "GUEST")
				// Discount rules: manage (business config) is USER only
				.requestMatchers(HttpMethod.POST,   "/discountrules").hasRole("USER")
				.requestMatchers(HttpMethod.PUT,    "/discountrules/**").hasRole("USER")
				.requestMatchers(HttpMethod.DELETE, "/discountrules/**").hasRole("USER")

				// everything else (web pages: /helloworld, /guest, etc.) just needs login
				.anyRequest().authenticated())
			.formLogin(form -> form
				// custom login page (with the "Continue as guest" button)
				.loginPage("/login")
				.permitAll()
				// redirect based on role: guests -> /guest, everyone else -> /helloworld
				.successHandler(roleBasedSuccessHandler()))
			// HTTP Basic so API clients (Postman, curl) can authenticate with a header
			.httpBasic(Customizer.withDefaults())
			.build();
	}

	// origins allowed to call the API from a browser (Vite dev server for store-front)
	@Bean
	public CorsConfigurationSource corsConfigurationSource(
			@Value("${app.cors.allowed-origins:http://localhost:5173}") List<String> allowedOrigins) {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(allowedOrigins);
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}

	// the admin (USER role) comes from ADMIN_USERNAME / ADMIN_PASSWORD (see AdminCredentials);
	// "guest"/"guest" is the public read-only login the front end browses with
	@Bean
	public UserDetailsService userDetailsService(
			@Value("${app.admin.username}") String adminUsername,
			@Value("${app.admin.password:}") String adminPassword,
			@Value("${spring.datasource.url:}") String datasourceUrl) {
		UserDetails user = User.withUsername(adminUsername)
			.password(AdminCredentials.encodedPassword(adminPassword, datasourceUrl))
			.roles("USER")
			.build();
		UserDetails guest = User.withUsername("guest")
			.password("{noop}guest")
			.roles("GUEST")
			.build();
		return new InMemoryUserDetailsManager(user, guest);
	}

	private AuthenticationSuccessHandler roleBasedSuccessHandler() {
		return (request, response, authentication) -> {
			boolean isGuest = authentication.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_GUEST"));
			response.sendRedirect(isGuest ? "/guest" : "/helloworld");
		};
	}

}
