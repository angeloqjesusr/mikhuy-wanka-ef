package pe.org.mikhuywanka.controller;

import jakarta.validation.Valid;
import pe.org.mikhuywanka.model.DonacionAlimento;
import pe.org.mikhuywanka.model.EstadoDonacion;
import pe.org.mikhuywanka.model.Usuario;
import pe.org.mikhuywanka.service.DonacionService;
import pe.org.mikhuywanka.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador MVC para el CRUD completo de lotes de alimentos próximos a vencer.
 */
@Controller
@RequestMapping("/donaciones")
public class DonacionController {

    private static final List<String> DISTRITOS = List.of(
            "Huancayo Cercado", "El Tambo", "Chilca", "Pilcomayo", "San Agustín de Cajas", "Huancán"
    );
    private static final List<String> CATEGORIAS = List.of(
            "Panadería y Horno", "Frutas y Verduras", "Abarrotes y Menestras", "Lácteos y Frescos", "Comida Preparada"
    );

    private final DonacionService donacionService;
    private final UsuarioService usuarioService;

    public DonacionController(DonacionService donacionService, UsuarioService usuarioService) {
        this.donacionService = donacionService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String distrito,
                         @RequestParam(required = false) String categoria,
                         @RequestParam(required = false) EstadoDonacion estado,
                         Authentication auth,
                         Model model) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        model.addAttribute("usuarioActual", actual);
        model.addAttribute("donaciones", donacionService.buscarConFiltros(distrito, categoria, estado));
        model.addAttribute("distritos", DISTRITOS);
        model.addAttribute("categorias", CATEGORIAS);
        model.addAttribute("estados", EstadoDonacion.values());
        model.addAttribute("distritoSel", distrito);
        model.addAttribute("categoriaSel", categoria);
        model.addAttribute("estadoSel", estado);
        return "donaciones/lista";
    }

    @GetMapping("/nueva")
    public String formularioNueva(Model model) {
        model.addAttribute("donacion", new DonacionAlimento());
        model.addAttribute("distritos", DISTRITOS);
        model.addAttribute("categorias", CATEGORIAS);
        model.addAttribute("modoEdicion", false);
        return "donaciones/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("donacion") DonacionAlimento donacion,
                          BindingResult bindingResult,
                          Authentication auth,
                          Model model,
                          RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("distritos", DISTRITOS);
            model.addAttribute("categorias", CATEGORIAS);
            model.addAttribute("modoEdicion", donacion.getId() != null);
            return "donaciones/formulario";
        }
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        try {
            if (donacion.getId() == null) {
                DonacionAlimento creada = donacionService.crearLote(donacion, actual);
                redirect.addFlashAttribute("mensajeExito",
                        "Lote " + creada.getCodigoLote() + " publicado con éxito (" + creada.getRacionesEstimadas() + " raciones estimadas).");
            } else {
                DonacionAlimento act = donacionService.actualizarLote(donacion.getId(), donacion, actual);
                redirect.addFlashAttribute("mensajeExito", "Lote " + act.getCodigoLote() + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/donaciones";
    }

    @GetMapping("/editar/{id}")
    public String formularioEditar(@PathVariable Long id, Authentication auth, Model model, RedirectAttributes redirect) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        try {
            DonacionAlimento lote = donacionService.obtenerParaEdicion(id, actual);
            model.addAttribute("donacion", lote);
            model.addAttribute("distritos", DISTRITOS);
            model.addAttribute("categorias", CATEGORIAS);
            model.addAttribute("modoEdicion", true);
            return "donaciones/formulario";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/donaciones";
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        Usuario actual = usuarioService.buscarPorEmail(auth.getName());
        try {
            donacionService.eliminarLote(id, actual);
            redirect.addFlashAttribute("mensajeExito", "Lote eliminado correctamente del tablero.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/donaciones";
    }
}
