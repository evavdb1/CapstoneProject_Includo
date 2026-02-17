package org.evavdb1.includo.config;

import org.evavdb1.includo.security.JwtAuthenticationEntryPoint;
import org.evavdb1.includo.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

/**
 * Security Configuration
 * Configures JWT authentication, CORS, and endpoint security
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Password encoder bean (BCrypt)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication provider
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Authentication manager bean
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * CORS configuration
     * Allow frontend to make requests from different origin
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow frontend origins (adjust for production)
        configuration.setAllowedOriginPatterns(Arrays.asList(
                "http://localhost:3000",
                "http://localhost:4200",
                "http://localhost:8080",
                "http://localhost:5173"
        ));

        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));

        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With"
        ));

        configuration.setExposedHeaders(Arrays.asList(
                "Authorization"
        ));

        configuration.setAllowCredentials(true);

        // Max age for preflight requests
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    /**
     * Security filter chain
     * Configures which endpoints require authentication and which roles can access them
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        // public endpoints
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // H2 console (development only - disable in production!)
                        .requestMatchers("/h2-console/**").permitAll()

                        // swagger/OpenAPI
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/v3/api-docs",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()

                        // admin endpoints
                        .requestMatchers(HttpMethod.POST, "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/schools").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/schools/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/schools/**").hasRole("ADMIN")
                        .requestMatchers("/api/goals/import").hasRole("ADMIN")

                        // goals endpoints
                        .requestMatchers(HttpMethod.POST, "/api/goals/custom").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.PUT, "/api/goals/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")

                        // view-only endpoints
                        .requestMatchers(HttpMethod.GET, "/api/children/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/goals/**").authenticated()

                        // changes allowed endpoints
                        .requestMatchers(HttpMethod.POST, "/api/children").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.PUT, "/api/children/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.DELETE, "/api/children/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")

                        .requestMatchers(HttpMethod.POST, "/api/children/*/goals").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.PUT, "/api/child-goals/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.DELETE, "/api/child-goals/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")

                        .requestMatchers(HttpMethod.POST, "/api/evaluations").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.PUT, "/api/evaluations/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")
                        .requestMatchers(HttpMethod.DELETE, "/api/evaluations/**").hasAnyRole("ADMIN", "LEERONDERSTEUNER", "ZORGLEERKRACHT", "LEERKRACHT")

                        // all other requests, require authentication
                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // disable frame options for H2 console (development only)
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}