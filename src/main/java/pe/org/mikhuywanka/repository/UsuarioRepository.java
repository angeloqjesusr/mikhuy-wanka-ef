package pe.org.mikhuywanka.repository;

import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRolAndActivoTrue(Rol rol);
}
