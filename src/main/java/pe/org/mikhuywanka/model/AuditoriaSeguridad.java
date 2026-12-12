package pe.org.mikhuywanka.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Bitácora persistente de seguridad (Principio de No Repudio y Monitoreo - Unidad 4).
 * Registra inicios de sesión, intentos fallidos, operaciones CRUD críticas y bloqueos IDOR.
 */
@Entity
@Table(name = "auditoria_seguridad")
public class AuditoriaSeguridad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long id;

    @Column(name = "fecha_evento", nullable = false)
    private LocalDateTime fechaEvento = LocalDateTime.now();

    @Column(name = "usuario_email", nullable = false, length = 120)
    private String usuarioEmail;

    @Column(name = "tipo_evento", nullable = false, length = 40)
    private String tipoEvento;

    @Column(name = "detalle", nullable = false, length = 400)
    private String detalle;

    @Column(name = "nivel_riesgo", nullable = false, length = 20)
    private String nivelRiesgo;

    public AuditoriaSeguridad() {}

    public AuditoriaSeguridad(String usuarioEmail, String tipoEvento, String detalle, String nivelRiesgo) {
        this.fechaEvento = LocalDateTime.now();
        this.usuarioEmail = usuarioEmail;
        this.tipoEvento = tipoEvento;
        this.detalle = detalle;
        this.nivelRiesgo = nivelRiesgo;
    }

    public Long getId() { return id; }
    public LocalDateTime getFechaEvento() { return fechaEvento; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public String getTipoEvento() { return tipoEvento; }
    public String getDetalle() { return detalle; }
    public String getNivelRiesgo() { return nivelRiesgo; }
}
