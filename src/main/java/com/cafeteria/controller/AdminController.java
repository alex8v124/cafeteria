package com.cafeteria.controller;

import com.cafeteria.dto.PedidoDTO;
import com.cafeteria.dto.ProductoDTO;
import com.cafeteria.dto.UsuarioDTO;
import com.cafeteria.entity.Pedido;
import com.cafeteria.service.PedidoService;
import com.cafeteria.service.ProductoService;
import com.cafeteria.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
    
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final PedidoService pedidoService;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Obtener estadísticas
        List<UsuarioDTO> usuarios = usuarioService.listarTodos();
        List<ProductoDTO> productos = productoService.listarTodos();
        
        // Pedidos de hoy
        LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
        LocalDateTime finHoy = LocalDate.now().atTime(23, 59, 59);
        List<PedidoDTO> pedidosHoy = pedidoService.listarPorFecha(inicioHoy, finHoy);
        
        // Calcular ventas de hoy
        BigDecimal ventasHoy = pedidosHoy.stream()
            .filter(p -> p.getEstado() != Pedido.EstadoPedido.CANCELADO)
            .map(PedidoDTO::getTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Pedidos recientes (últimos 10)
        List<PedidoDTO> pedidosRecientes = pedidoService.listarTodos()
            .stream()
            .sorted((p1, p2) -> p2.getFecha().compareTo(p1.getFecha()))
            .limit(10)
            .toList();
        
        // Pedidos pendientes
        List<PedidoDTO> pedidosPendientes = pedidoService.listarPorEstado(Pedido.EstadoPedido.PENDIENTE);
        
        // Agregar datos al modelo
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("pedidosHoy", pedidosHoy.size());
        model.addAttribute("ventasHoy", ventasHoy);
        model.addAttribute("pedidosRecientes", pedidosRecientes);
        model.addAttribute("pedidosPendientes", pedidosPendientes.size());
        
        return "admin/dashboard";
    }
}
