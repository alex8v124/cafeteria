package com.cafeteria.controller;

import com.cafeteria.dto.CarritoDTO;
import com.cafeteria.dto.DetallePedidoDTO;
import com.cafeteria.dto.PedidoDTO;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Usuario;
import com.cafeteria.repository.UsuarioRepository;
import com.cafeteria.service.CarritoService;
import com.cafeteria.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {
    
    private final PedidoService pedidoService;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public String listar(@RequestParam(required = false) String estado, Model model) {
        if (estado != null) {
            model.addAttribute("pedidos", pedidoService.listarPorEstado(Pedido.EstadoPedido.valueOf(estado)));
        } else {
            model.addAttribute("pedidos", pedidoService.listarTodos());
        }
        return "pedidos/lista";
    }
    
    @GetMapping("/mis-pedidos")
    public String misPedidos(Authentication authentication, Model model) {
        String correo = authentication.getName();
        Usuario usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        model.addAttribute("pedidos", pedidoService.listarPorUsuario(usuario.getIdUsuario()));
        return "pedidos/mis-pedidos";
    }
    
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Integer id, Model model) {
        PedidoDTO pedido = pedidoService.buscarPorId(id);
        model.addAttribute("pedido", pedido);
        return "pedidos/detalle";
    }
    
    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        String sessionId = session.getId();
        CarritoDTO carrito = carritoService.obtenerCarrito(sessionId);
        
        if (carrito.getItems().isEmpty()) {
            return "redirect:/carrito";
        }
        
        model.addAttribute("carrito", carrito);
        return "pedidos/checkout";
    }
    
    @PostMapping("/confirmar")
    public String confirmar(@RequestParam Pedido.TipoEntrega tipoEntrega,
                           HttpSession session,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            String correo = authentication.getName();
            Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            String sessionId = session.getId();
            CarritoDTO carrito = carritoService.obtenerCarrito(sessionId);
            
            if (carrito.getItems().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "El carrito está vacío");
                return "redirect:/carrito";
            }
            
            // Crear pedido
            PedidoDTO pedidoDTO = new PedidoDTO();
            pedidoDTO.setIdUsuario(usuario.getIdUsuario());
            pedidoDTO.setTipoEntrega(tipoEntrega);
            
            // Convertir items del carrito a detalles
            pedidoDTO.setDetalles(carrito.getItems().stream()
                .map(item -> {
                    DetallePedidoDTO detalle = new DetallePedidoDTO();
                    detalle.setIdProducto(item.getIdProducto());
                    detalle.setCantidad(item.getCantidad());
                    return detalle;
                })
                .collect(Collectors.toList()));
            
            PedidoDTO pedidoCreado = pedidoService.crear(pedidoDTO);
            
            // Limpiar carrito
            carritoService.limpiarCarrito(sessionId);
            
            redirectAttributes.addFlashAttribute("mensaje", "Pedido realizado exitosamente");
            return "redirect:/pedidos/detalle/" + pedidoCreado.getIdPedido();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/carrito";
        }
    }
    
    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public String cambiarEstado(@PathVariable Integer id,
                               @RequestParam Pedido.EstadoPedido estado,
                               RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cambiarEstado(id, estado);
            redirectAttributes.addFlashAttribute("mensaje", "Estado actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos";
    }
    
    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.cancelar(id);
            redirectAttributes.addFlashAttribute("mensaje", "Pedido cancelado");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/mis-pedidos";
    }
}
