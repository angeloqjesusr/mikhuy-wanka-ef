package pe.org.mikhuywanka.repository;

import jakarta.persistence.LockModeType;
import pe.org.mikhuywanka.model.DonacionAlimento;
import pe.org.mikhuywanka.model.EstadoDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA con consultas parametrizadas (protección nativa contra SQL Injection)
 * y JOIN FETCH para evitar el problema N+1 de Hibernate.
 */
public interface DonacionAlimentoRepository extends JpaRepository<DonacionAlimento, Long> {

    @Query("SELECT d FROM DonacionAlimento d JOIN FETCH d.donante " +
           "WHERE (:distrito IS NULL OR :distrito = '' OR d.distrito = :distrito) " +
           "AND (:categoria IS NULL OR :categoria = '' OR d.categoria = :categoria) " +
           "AND (:estado IS NULL OR d.estado = :estado) " +
           "ORDER BY d.fechaVencimiento ASC, d.fechaPublicacion DESC")
    List<DonacionAlimento> buscarConFiltros(
            @Param("distrito") String distrito,
            @Param("categoria") String categoria,
            @Param("estado") EstadoDonacion estado);

    @Query("SELECT d FROM DonacionAlimento d JOIN FETCH d.donante WHERE d.id = :id")
    Optional<DonacionAlimento> findByIdWithDonante(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DonacionAlimento d WHERE d.id = :id")
    Optional<DonacionAlimento> findByIdForUpdate(@Param("id") Long id);

    @Modifying
    @Query("UPDATE DonacionAlimento d SET d.estado = 'VENCIDO' WHERE d.estado = 'DISPONIBLE' AND d.fechaVencimiento < :hoy")
    int marcarLotesVencidos(@Param("hoy") LocalDate hoy);

    @Query("SELECT d FROM DonacionAlimento d JOIN FETCH d.donante WHERE d.estado = 'DISPONIBLE' ORDER BY d.fechaVencimiento ASC")
    List<DonacionAlimento> findDisponiblesConDonante();

    @Query("SELECT COALESCE(SUM(d.cantidadKg), 0) FROM DonacionAlimento d WHERE d.estado IN ('RESERVADO', 'ENTREGADO')")
    BigDecimal sumarKgRescatados();

    @Query("SELECT COALESCE(SUM(d.racionesEstimadas), 0) FROM DonacionAlimento d WHERE d.estado IN ('RESERVADO', 'ENTREGADO')")
    Long sumarRacionesRescatadas();

    long countByEstado(EstadoDonacion estado);
}
