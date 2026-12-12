package pe.org.mikhuywanka.security;

import pe.org.mikhuywanka.service.AuditoriaService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Escucha eventos de autenticación para alimentar la bitácora de No Repudio y Monitoreo.
 */
@Component
public class AuthEventListener {

    private final AuditoriaService auditoriaService;

    public AuthEventListener(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        String email = event.getAuthentication().getName();
        auditoriaService.registrar(email, "LOGIN_EXITOSO",
                "Inicio de sesión autenticado correctamente.", "BAJO");
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        String email = event.getAuthentication().getName();
        auditoriaService.registrar(email != null ? email : "desconocido", "LOGIN_FALLIDO",
                "Intento fallido de autenticación: " + event.getException().getMessage(), "MEDIO");
    }
}
