package com.cafeteria.controller;

import com.cafeteria.entity.Inventario;
import com.cafeteria.entity.Usuario;
import com.cafeteria.repository.UsuarioRepository;
import com.cafeteria.service.InventarioService;
import com.cafeteria.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/inventario")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
public class InventarioController {

    private final InventarioService inventarioService;
    private final ProductoService productoService;
    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public String listar(Model model) {
        List<Inventario> inventarios = inventarioService.listarTodos(); // Debes tener este método en el servicio
        List<Inventario> productosBajoStock = inventarioService.listarProductosBajoStock();

        model.addAttribute("inventarios", inventarios);
        model.addAttribute("productosBajoStock", productosBajoStock);

        return "inventario/lista";
    }

    @GetMapping("/producto/{id}")
    public String verMovimientos(@PathVariable Integer id, Model model) {
        model.addAttribute("producto", productoService.buscarPorId(id));
        model.addAttribute("inventario", inventarioService.obtenerPorProducto(id));
        model.addAttribute("movimientos", inventarioService.obtenerMovimientosPorProducto(id));
        return "inventario/movimientos";
    }

    @PostMapping("/ajustar")
    public String ajustarStock(@RequestParam Integer idProducto,
                              @RequestParam Integer cantidad,
                              @RequestParam String motivo,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            String correo = authentication.getName();
            Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            inventarioService.ajustarStock(idProducto, cantidad, motivo, usuario.getIdUsuario());
            redirectAttributes.addFlashAttribute("mensaje", "Stock ajustado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventario";
    }
}

