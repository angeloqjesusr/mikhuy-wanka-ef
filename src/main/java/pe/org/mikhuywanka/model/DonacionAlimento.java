package pe.org.mikhuywanka.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Entidad JPA que modela un lote de alimentos próximos a vencer publicado
 * por un comercio donante en Huancayo, El Tambo o Chilca.
 */
@Entity
@Table(name = "donaciones_alimentos")
public class DonacionAlimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_donacion")
    private Long id;

    @Column(name = "codigo_lote", nullable = false, unique = true, length = 25)
    private String codigoLote;

    @NotBlank(message = "El título del lote es obligatorio")
    @Size(min = 4, max = 120, message = "El título debe tener entre 4 y 120 caracteres")
    @Column(name = "titulo", nullable = false, length = 120)
    private String titulo;

    @NotBlank(message = "Seleccione una categoría alimentaria")
    @Column(name = "categoria", nullable = false, length = 40)
    private String categoria;

    @NotBlank(message = "Incluya una descripción y condiciones de conservación")
    @Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres")
    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @NotNull(message = "La cantidad en kilogramos es obligatoria")
    @DecimalMin(value = "0.5", message = "La cantidad mínima donable es 0.5 kg")
    @DecimalMax(value = "2000.0", message = "La cantidad máxima por lote es 2,000 kg")
    @Column(name = "cantidad_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidadKg;

    @Column(name = "raciones_estimadas", nullable = false)
    private Integer racionesEstimadas = 0;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    @FutureOrPresent(message = "No se pueden publicar alimentos ya vencidos (inocuidad alimentaria)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @NotBlank(message = "Seleccione el distrito de recojo")
    @Column(name = "distrito", nullable = false, length = 50)
    private String distrito;

    @NotBlank(message = "Indique la dirección exacta o referencia en Huancayo")
    @Size(min = 5, max = 180)
    @Column(name = "direccion_recojo", nullable = false, length = 180)
    private String direccionRecojo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoDonacion estado = EstadoDonacion.DISPONIBLE;

    @Column(name = "fecha_publicacion", nullable = false)
    private LocalDateTime fechaPublicacion = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_donante", nullable = false)
    private Usuario donante;

    public DonacionAlimento() {}

    /**
     * Calcula los días restantes hasta el vencimiento para priorización urgente.
     */
    @Transient
    public long getDiasParaVencer() {
        if (fechaVencimiento == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getCantidadKg() { return cantidadKg; }
    public void setCantidadKg(BigDecimal cantidadKg) { this.cantidadKg = cantidadKg; }

    public Integer getRacionesEstimadas() { return racionesEstimadas; }
    public void setRacionesEstimadas(Integer racionesEstimadas) { this.racionesEstimadas = racionesEstimadas; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }

    public String getDireccionRecojo() { return direccionRecojo; }
    public void setDireccionRecojo(String direccionRecojo) { this.direccionRecojo = direccionRecojo; }

    public EstadoDonacion getEstado() { return estado; }
    public void setEstado(EstadoDonacion estado) { this.estado = estado; }

    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDateTime fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public Usuario getDonante() { return donante; }
    public void setDonante(Usuario donante) { this.donante = donante; }
}
