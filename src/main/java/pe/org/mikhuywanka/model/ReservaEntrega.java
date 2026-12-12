package pe.org.mikhuywanka.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad JPA que registra la reserva y confirmación de entrega de un lote
 * alimentario a un comedor popular u olla común beneficiaria.
 */
@Entity
@Table(name = "reservas_entregas")
public class ReservaEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Long id;

    @Column(name = "codigo_reserva", nullable = false, unique = true, length = 25)
    private String codigoReserva;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva = LocalDateTime.now();

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;

    @Column(name = "observaciones", length = 300)
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 25)
    private EstadoReserva estado = EstadoReserva.PENDIENTE_RECOJO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_donacion", nullable = false)
    private DonacionAlimento donacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_comedor", nullable = false)
    private Usuario comedor;

    public ReservaEntrega() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoReserva() { return codigoReserva; }
    public void setCodigoReserva(String codigoReserva) { this.codigoReserva = codigoReserva; }

    public LocalDateTime getFechaReserva() { return fechaReserva; }
    public void setFechaReserva(LocalDateTime fechaReserva) { this.fechaReserva = fechaReserva; }

    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }

    public DonacionAlimento getDonacion() { return donacion; }
    public void setDonacion(DonacionAlimento donacion) { this.donacion = donacion; }

    public Usuario getComedor() { return comedor; }
    public void setComedor(Usuario comedor) { this.comedor = comedor; }
}
