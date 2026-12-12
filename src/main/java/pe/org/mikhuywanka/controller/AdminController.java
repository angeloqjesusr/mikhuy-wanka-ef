package pe.org.mikhuywanka.controller;

import pe.org.mikhuywanka.model.Rol;
import pe.org.mikhuywanka.service.AuditoriaService;
import pe.org.mikhuywanka.service.UsuarioService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador restringido exclusivamente al rol ADMIN (RBAC + @PreAuthorize).
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UsuarioService usuarioService;
    private final AuditoriaService auditoriaService;

    public AdminController(UsuarioService usuarioService, AuditoriaService auditoriaService) {
        this.usuarioService = usuarioService;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        model.addAttribute("roles", Rol.values());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/estado")
    public String alternarEstado(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        try {
            usuarioService.cambiarEstadoActivo(id, auth.getName());
            redirect.addFlashAttribute("mensajeExito", "Estado de la cuenta actualizado y registrado en auditoría.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/rol")
    public String cambiarRol(@PathVariable Long id,
                             @RequestParam("nuevoRol") Rol nuevoRol,
                             Authentication auth,
                             RedirectAttributes redirect) {
        try {
            usuarioService.actualizarRol(id, nuevoRol, auth.getName());
            redirect.addFlashAttribute("mensajeExito", "Rol RBAC actualizado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/auditoria")
    public String verAuditoria(Model model) {
        model.addAttribute("eventos", auditoriaService.listarRecientes());
        return "admin/auditoria";
    }
}
