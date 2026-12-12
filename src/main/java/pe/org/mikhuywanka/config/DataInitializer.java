package pe.org.mikhuywanka.config;

import pe.org.mikhuywanka.model.*;
import pe.org.mikhuywanka.repository.AuditoriaSeguridadRepository;
import pe.org.mikhuywanka.repository.DonacionAlimentoRepository;
import pe.org.mikhuywanka.repository.ReservaEntregaRepository;
import pe.org.mikhuywanka.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Inicializador automático de datos demostrativos contextualizados en Huancayo, Junín.
 * Genera hashes BCrypt reales al primer arranque para garantizar acceso inmediato.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final DonacionAlimentoRepository donacionRepository;
    private final ReservaEntregaRepository reservaRepository;
    private final AuditoriaSeguridadRepository auditoriaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           DonacionAlimentoRepository donacionRepository,
                           ReservaEntregaRepository reservaRepository,
                           AuditoriaSeguridadRepository auditoriaRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.donacionRepository = donacionRepository;
        this.reservaRepository = reservaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        // 1. Usuarios demostrativos con 3 roles RBAC distintos
        Usuario admin = crearUsuario("Angelo Quintana Rosales", "Red Solidaria Mikhuy Wanka",
                "Huancayo Cercado", "986536482", "admin@mikhuywanka.pe", "Admin2026*", Rol.ADMIN);

        Usuario donante1 = crearUsuario("Carlos Quispe Huamán", "Panadería y Pastelería Wanka Real",
                "Huancayo Cercado", "964112233", "donante@mikhuywanka.pe", "Donante2026*", Rol.DONANTE);

        Usuario donante2 = crearUsuario("Rosa Mendoza Palacios", "Puesto Mayorista Valle del Mantaro - Mercado Modelo",
                "El Tambo", "954887766", "mercado@mikhuywanka.pe", "Donante2026*", Rol.DONANTE);

        Usuario comedor1 = crearUsuario("María Elena Torres", "Comedor Popular Virgen de Cocharcas",
                "Chilca", "987654321", "comedor@mikhuywanka.pe", "Comedor2026*", Rol.COMEDOR);

        Usuario comedor2 = crearUsuario("Juana Rojas Condori", "Olla Común Justicia, Paz y Vida",
                "El Tambo", "976543210", "ollacomun@mikhuywanka.pe", "Comedor2026*", Rol.COMEDOR);

        // 2. Lotes de alimentos próximos a vencer en Huancayo
        DonacionAlimento d1 = crearDonacion("MW-HYO001", "Pan francés y bollos integrales del día",
                "Panadería y Horno", "Excedente de horneado matutino en bolsas selladas grado alimentario. Apto para consumo inmediato.",
                new BigDecimal("18.50"), 46, LocalDate.now().plusDays(1), "Huancayo Cercado",
                "Jr. Ancash 480, a media cuadra del Parque Constitución", EstadoDonacion.DISPONIBLE, donante1);

        DonacionAlimento d2 = crearDonacion("MW-HYO002", "Papa blanca, zanahoria y zapallo macre maduro",
                "Frutas y Verduras", "Verduras frescas con maduración avanzada, ideales para sopas, guisos y segundos del día.",
                new BigDecimal("42.00"), 105, LocalDate.now().plusDays(2), "El Tambo",
                "Av. Mariscal Castilla 1420 - Mercado Mayorista Puerta 2", EstadoDonacion.DISPONIBLE, donante2);

        DonacionAlimento d3 = crearDonacion("MW-HYO003", "Yogurt natural y queso fresco pasteurizado",
                "Lácteos y Frescos", "Lote refrigerado con cadena de frío intacta, fecha de consumo preferente en 48 horas.",
                new BigDecimal("14.00"), 35, LocalDate.now().plusDays(2), "Huancayo Cercado",
                "Calle Real 715, Minimarket Mantaro", EstadoDonacion.DISPONIBLE, donante1);

        DonacionAlimento d4 = crearDonacion("MW-HYO004", "Arroz superior y lentejas (empaque próximo a caducar)",
                "Abarrotes y Menestras", "Bolsas cerradas de fábrica sin daños, próximas a fecha de rotación comercial (5 días).",
                new BigDecimal("30.00"), 75, LocalDate.now().plusDays(5), "El Tambo",
                "Jr. Julio Sumar 310, El Tambo", EstadoDonacion.RESERVADO, donante2);

        DonacionAlimento d5 = crearDonacion("MW-HYO005", "Fruta de estación (plátano, manzana y mandarina)",
                "Frutas y Verduras", "Cajas de fruta madura clasificada y lavada para desayunos infantiles comunitarios.",
                new BigDecimal("26.00"), 65, LocalDate.now().plusDays(1), "Chilca",
                "Av. 9 de Diciembre 620, Chilca", EstadoDonacion.ENTREGADO, donante2);

        // 3. Reservas y entregas con trazabilidad
        ReservaEntrega r1 = new ReservaEntrega();
        r1.setCodigoReserva("RES-HYO101");
        r1.setDonacion(d4);
        r1.setComedor(comedor1);
        r1.setEstado(EstadoReserva.PENDIENTE_RECOJO);
        r1.setObservaciones("Recojo programado hoy a las 4:00 PM con movilidad comunitaria.");
        reservaRepository.save(r1);

        ReservaEntrega r2 = new ReservaEntrega();
        r2.setCodigoReserva("RES-HYO100");
        r2.setDonacion(d5);
        r2.setComedor(comedor2);
        r2.setEstado(EstadoReserva.ENTREGADO);
        r2.setFechaEntrega(LocalDateTime.now().minusHours(5));
        r2.setObservaciones("Recibido conforme en buen estado; benefició a 65 personas adultas mayores y niños.");
        reservaRepository.save(r2);

        // 4. Evento inicial de auditoría
        auditoriaRepository.save(new AuditoriaSeguridad(
                admin.getEmail(), "INICIALIZACION_SISTEMA",
                "Semilla inicial cargada con 5 actores RBAC en Huancayo y políticas Zero Trust activas.", "BAJO"));
    }

    private Usuario crearUsuario(String nombre, String org, String distrito, String tel,
                                 String email, String pass, Rol rol) {
        Usuario u = new Usuario();
        u.setNombreCompleto(nombre);
        u.setOrganizacion(org);
        u.setDistrito(distrito);
        u.setTelefono(tel);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(pass));
        u.setRol(rol);
        u.setActivo(true);
        return usuarioRepository.save(u);
    }

    private DonacionAlimento crearDonacion(String cod, String titulo, String cat, String desc,
                                           BigDecimal kg, int raciones, LocalDate venc,
                                           String distrito, String dir, EstadoDonacion est, Usuario donante) {
        DonacionAlimento d = new DonacionAlimento();
        d.setCodigoLote(cod);
        d.setTitulo(titulo);
        d.setCategoria(cat);
        d.setDescripcion(desc);
        d.setCantidadKg(kg);
        d.setRacionesEstimadas(raciones);
        d.setFechaVencimiento(venc);
        d.setDistrito(distrito);
        d.setDireccionRecojo(dir);
        d.setEstado(est);
        d.setDonante(donante);
        return donacionRepository.save(d);
    }
}
