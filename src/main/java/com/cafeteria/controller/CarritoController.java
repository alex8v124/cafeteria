package com.cafeteria.controller;

import com.cafeteria.dto.CarritoDTO;
import com.cafeteria.service.CarritoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {
    
    private final CarritoService carritoService;
    
    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        String sessionId = session.getId();
        CarritoDTO carrito = carritoService.obtenerCarrito(sessionId);
        model.addAttribute("carrito", carrito);
        return "carrito/ver";
    }
    
    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer idProducto,
                         @RequestParam(defaultValue = "1") Integer cantidad,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        try {
            String sessionId = session.getId();
            carritoService.agregarItem(sessionId, idProducto, cantidad);
            redirectAttributes.addFlashAttribute("mensaje", "Producto agregado al carrito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }
    
    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Integer idProducto,
                            @RequestParam Integer cantidad,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        try {
            String sessionId = session.getId();
            carritoService.actualizarCantidad(sessionId, idProducto, cantidad);
            redirectAttributes.addFlashAttribute("mensaje", "Cantidad actualizada");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito";
    }
    
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idProducto,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            String sessionId = session.getId();
            carritoService.eliminarItem(sessionId, idProducto);
            redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado del carrito");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/carrito";
    }
    
    @PostMapping("/limpiar")
    public String limpiar(HttpSession session, RedirectAttributes redirectAttributes) {
        String sessionId = session.getId();
        carritoService.limpiarCarrito(sessionId);
        redirectAttributes.addFlashAttribute("mensaje", "Carrito vaciado");
        return "redirect:/carrito";
    }
}
