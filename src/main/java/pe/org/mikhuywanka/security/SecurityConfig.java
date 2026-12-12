package pe.org.mikhuywanka.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Plan de Seguridad de Acceso a la Aplicación Web (Unidad 4):
 * - Principio Zero Trust (denegación por defecto: .anyRequest().authenticated()).
 * - Control de Acceso Basado en Roles (RBAC): ADMIN, DONANTE y COMEDOR.
 * - Protección CSRF activa en todos los formularios POST.
 * - Cifrado adaptativo de contraseñas mediante BCrypt (factor 10).
 * - Cabeceras de endurecimiento HTTP (CSP, X-Frame-Options: DENY, X-Content-Type-Options).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Control de acceso basado en roles (RBAC + Zero Trust)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/registro", "/css/**", "/js/**", "/error", "/acceso-denegado").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/donaciones/nueva", "/donaciones/guardar", "/donaciones/editar/**", "/donaciones/eliminar/**")
                    .hasAnyRole("DONANTE", "ADMIN")
                .requestMatchers("/reservas/crear/**").hasAnyRole("COMEDOR", "ADMIN")
                .requestMatchers("/panel", "/donaciones/**", "/reservas/**").authenticated()
                .anyRequest().authenticated()
            )
            // 2. Autenticación basada en formulario con protección CSRF nativa
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/panel", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            // 3. Cierre de sesión seguro con invalidación de sesión y cookies
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            // 4. Manejo explícito de accesos no autorizados (HTTP 403)
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado")
            )
            // 5. Cabeceras de seguridad defensiva contra XSS, Clickjacking y MIME Sniffing
            .headers(headers -> headers
                .contentTypeOptions(Customizer.withDefaults())
                .frameOptions(frame -> frame.deny())
                .contentSecurityPolicy(csp -> csp.policyDirectives(
                    "default-src 'self'; " +
                    "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com; " +
                    "font-src 'self' https://cdn.jsdelivr.net https://fonts.gstatic.com; " +
                    "script-src 'self' https://cdn.jsdelivr.net; " +
                    "img-src 'self' data:;"
                ))
            );

        return http.build();
    }
}
