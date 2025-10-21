package com.cafeteria.controller;

import com.cafeteria.dto.ProductoDTO;
import com.cafeteria.entity.Producto;
import com.cafeteria.service.CategoriaService;
import com.cafeteria.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {
    
    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    
    @GetMapping
    public String listar(@RequestParam(required = false) Integer categoria, Model model) {
        if (categoria != null) {
            model.addAttribute("productos", productoService.listarPorCategoria(categoria));
        } else {
            model.addAttribute("productos", productoService.listarActivos());
        }
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "productos/lista";
    }
    
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String listarAdmin(Model model) {
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "productos/admin-lista";
    }
    
    @GetMapping("/nuevo")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("producto", new ProductoDTO());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "productos/formulario";
    }
    
    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model) {
        ProductoDTO producto = productoService.buscarPorId(id);
        model.addAttribute("producto", producto);
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "productos/formulario";
    }
    
    @PostMapping("/guardar")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public String guardar(@Valid @ModelAttribute("producto") ProductoDTO productoDTO,
                         BindingResult result,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        System.out.println("[v0] Recibiendo petición para guardar producto");
        System.out.println("[v0] ID Producto: " + productoDTO.getIdProducto());
        System.out.println("[v0] Nombre: " + productoDTO.getNombre());
        System.out.println("[v0] Precio: " + productoDTO.getPrecio());
        System.out.println("[v0] Categoría: " + productoDTO.getIdCategoria());
        
        if (result.hasErrors()) {
            System.out.println("[v0] Errores de validación encontrados:");
            result.getAllErrors().forEach(error -> 
                System.out.println("[v0] - " + error.getDefaultMessage())
            );
            model.addAttribute("categorias", categoriaService.listarTodas());
            model.addAttribute("error", "Por favor corrija los errores en el formulario");
            return "productos/formulario";
        }
        
        try {
            if (productoDTO.getIdProducto() == null) {
                System.out.println("[v0] Creando nuevo producto...");
                productoService.crear(productoDTO);
                redirectAttributes.addFlashAttribute("mensaje", "Producto creado exitosamente");
                redirectAttributes.addFlashAttribute("tipo", "success");
            } else {
                System.out.println("[v0] Actualizando producto existente...");
                productoService.actualizar(productoDTO.getIdProducto(), productoDTO);
                redirectAttributes.addFlashAttribute("mensaje", "Producto actualizado exitosamente");
                redirectAttributes.addFlashAttribute("tipo", "success");
            }
            return "redirect:/productos/admin";
        } catch (Exception e) {
            System.out.println("[v0] Error al guardar producto: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al guardar: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipo", "danger");
            return "redirect:/productos/admin";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            productoService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos/admin";
    }
    
    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
    public String cambiarEstado(@PathVariable Integer id,
                               @RequestParam Producto.Estado estado,
                               RedirectAttributes redirectAttributes) {
        try {
            productoService.cambiarEstado(id, estado);
            redirectAttributes.addFlashAttribute("mensaje", "Estado actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos/admin";
    }
    
    @GetMapping("/detalle/{id}")
    public String verDetalle(@PathVariable Integer id, Model model) {
        ProductoDTO producto = productoService.buscarPorId(id);
        model.addAttribute("producto", producto);
        return "productos/detalle";
    }
}
