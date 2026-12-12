package pe.org.mikhuywanka.service;

import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de gestión de cuentas de usuario con cifrado BCrypt y control de roles RBAC.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public long contarComedoresActivos() {
        return usuarioRepository.countByRolAndActivoTrue(Rol.COMEDOR);
    }

    public long contarDonantesActivos() {
        return usuarioRepository.countByRolAndActivoTrue(Rol.DONANTE);
    }

    @Transactional
    public Usuario registrarNuevoUsuario(Usuario usuario, String passwordPlano) {
        String emailNorm = usuario.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNorm)) {
            throw new IllegalArgumentException("El correo ya se encuentra registrado en Mikhuy Wanka.");
        }
        if (passwordPlano == null || passwordPlano.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres por política de seguridad.");
        }
        // Seguridad: impedir escalamiento de privilegios (nadie puede autorregistrarse como ADMIN)
        if (usuario.getRol() == Rol.ADMIN) {
            usuario.setRol(Rol.COMEDOR);
        }
        usuario.setEmail(emailNorm);
        usuario.setPasswordHash(passwordEncoder.encode(passwordPlano));
        usuario.setActivo(true);
        Usuario guardado = usuarioRepository.save(usuario);
        auditoriaService.registrar(emailNorm, "REGISTRO_USUARIO",
                "Nueva cuenta registrada con rol " + guardado.getRol() + " (" + guardado.getOrganizacion() + ").", "BAJO");
        return guardado;
    }

    @Transactional
    public void cambiarEstadoActivo(Long idUsuario, String adminEmail) {
        Usuario u = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (u.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new IllegalArgumentException("No puede desactivar su propia cuenta de administrador.");
        }
        u.setActivo(!u.isActivo());
        usuarioRepository.save(u);
        auditoriaService.registrar(adminEmail, "CAMBIO_ESTADO_USUARIO",
                "Cuenta " + u.getEmail() + " cambiada a estado activo=" + u.isActivo(), "MEDIO");
    }

    @Transactional
    public void actualizarRol(Long idUsuario, Rol nuevoRol, String adminEmail) {
        Usuario u = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (u.getEmail().equalsIgnoreCase(adminEmail) && nuevoRol != Rol.ADMIN) {
            throw new IllegalArgumentException("No puede quitarse su propio rol de administrador.");
        }
        Rol rolAnterior = u.getRol();
        u.setRol(nuevoRol);
        usuarioRepository.save(u);
        auditoriaService.registrar(adminEmail, "CAMBIO_ROL_RBAC",
                "Rol de " + u.getEmail() + " modificado de " + rolAnterior + " a " + nuevoRol, "ALTO");
    }
}
