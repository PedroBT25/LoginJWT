package backlogin.demo_jwt.Config;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;


import backlogin.demo_jwt.Jwt.JwtAuthenticationFilter;
import jakarta.persistence.*;


import static org.springframework.security.config.Customizer.withDefaults;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // Inyectamos nuestro filtro personalizado de autenticación JWT.
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // Inyectamos nuestro proveedor de autenticación (definido en ApplicationConfig).
    private final AuthenticationProvider authProvider;

    /**
     * Define la cadena de filtros de seguridad.
     * Esta es la configuración central de Spring Security, donde definimos qué
     * rutas están protegidas y cómo se maneja la autenticación.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        return http
                .cors(withDefaults())
                // Deshabilitamos la protección CSRF (Cross-Site Request Forgery)
                // Es común en APIs REST stateless donde no se usan cookies de sesión.
                .csrf(csrf ->
                        csrf
                                .disable())

                // Configuramos las reglas de autorización para las solicitudes HTTP.
                .authorizeHttpRequests(authRequest ->
                        authRequest
                                // Permite el acceso público a todas las rutas que comiencen con "/auth/**"
                                // (login, register, etc.)
                                .requestMatchers("/auth/**").permitAll()
                                // 2. Rutas protegidas solo para ADMIN.
                                // Se usa hasRole() para los roles de la enumeración Role.java.
                                .requestMatchers(HttpMethod.POST, "/api/v1/admin/register").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.GET, "/api/v1/admin/all").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.PUT, "/api/v1/admin/update/{id}").hasRole("ADMIN")
                                .requestMatchers(HttpMethod.DELETE, "/api/v1/admin/delete/{id}").hasRole("ADMIN")
                                // Exige que cualquier otra solicitud (como "/api/v1/demo")
                                // deba estar autenticada.
                                .anyRequest().authenticated()
                )

                // Configura la gestión de sesiones.
                .sessionManagement(sessionManager->
                        sessionManager
                                // Establece la política de creación de sesiones como STATELESS (sin estado).
                                // Esto es crucial para JWT: le decimos a Spring que no cree
                                // sesiones en el servidor, cada solicitud debe traer su token.
                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Establece el proveedor de autenticación que Spring Security debe usar.
                .authenticationProvider(authProvider)

                // Añade nuestro filtro JWT *antes* del filtro de autenticación estándar.
                // Esto asegura que nuestro filtro intercepte y valide el token
                // antes de que Spring intente manejar la autenticación.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                // Construye el objeto SecurityFilterChain.
                .build();


    }

}
