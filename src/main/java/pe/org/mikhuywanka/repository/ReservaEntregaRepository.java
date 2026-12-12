package pe.org.mikhuywanka.repository;

import pe.org.mikhuywanka.model.ReservaEntrega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ReservaEntregaRepository extends JpaRepository<ReservaEntrega, Long> {

    @Query("SELECT r FROM ReservaEntrega r JOIN FETCH r.donacion d JOIN FETCH d.donante JOIN FETCH r.comedor ORDER BY r.fechaReserva DESC")
    List<ReservaEntrega> findAllConDetalle();

    @Query("SELECT r FROM ReservaEntrega r JOIN FETCH r.donacion d JOIN FETCH d.donante JOIN FETCH r.comedor WHERE r.comedor.id = :comedorId ORDER BY r.fechaReserva DESC")
    List<ReservaEntrega> findByComedorConDetalle(@Param("comedorId") Long comedorId);

    @Query("SELECT r FROM ReservaEntrega r JOIN FETCH r.donacion d JOIN FETCH d.donante JOIN FETCH r.comedor WHERE d.donante.id = :donanteId ORDER BY r.fechaReserva DESC")
    List<ReservaEntrega> findByDonanteConDetalle(@Param("donanteId") Long donanteId);

    @Query("SELECT r FROM ReservaEntrega r JOIN FETCH r.donacion d JOIN FETCH d.donante JOIN FETCH r.comedor WHERE r.id = :id")
    Optional<ReservaEntrega> findByIdConDetalle(@Param("id") Long id);
}
