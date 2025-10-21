package com.cafeteria.controller;

import com.cafeteria.dto.PromocionForm;
import com.cafeteria.dto.ProductoDTO;
import com.cafeteria.entity.Producto;
import com.cafeteria.entity.Promocion;
import com.cafeteria.service.ProductoService;
import com.cafeteria.service.PromocionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controlador MVC para manejar vistas y formularios de Promociones.
 */
@Controller
@RequestMapping("/promociones")
@RequiredArgsConstructor
public class PromocionController {

    private final PromocionService promocionService;
    private final ProductoService productoService;

    /**
     * Lista todas las promociones.
     */
    @GetMapping
    public String listar(Model model) {
        List<Promocion> promociones = promocionService.listAll();
        model.addAttribute("promociones", promociones);
        return "promocion/list"; // templates/promocion/list.html
    }

    /**
     * Mostrar formulario vacío para crear una nueva promoción.
     * Pasa también los tipos, estados y la lista de productos (DTOs) para el select.
     */
    @GetMapping("/nuevo")
    public String crearForm(Model model) {
        if (!model.containsAttribute("promocionForm")) {
            model.addAttribute("promocionForm", new PromocionForm());
        }
        model.addAttribute("tipos", Promocion.TipoPromocion.values());
        model.addAttribute("estados", Promocion.EstadoPromocion.values());
        List<ProductoDTO> productos = productoService.listarTodos();
        model.addAttribute("productos", productos);
        return "promocion/form";
    }

    /**
     * Mostrar formulario para editar una promoción existente.
     */
    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Promocion promocion = promocionService.findById(id).orElse(null);
        if (promocion == null) {
            redirect.addFlashAttribute("error", "Promoción no encontrada");
            return "redirect:/promociones";
        }

        PromocionForm form = new PromocionForm();
        form.setIdPromocion(promocion.getIdPromocion());
        form.setNombre(promocion.getNombre());
        form.setDescripcion(promocion.getDescripcion());
        form.setTipo(promocion.getTipo() != null ? promocion.getTipo().name() : null);
        form.setFechaInicio(promocion.getFechaInicio());
        form.setFechaFin(promocion.getFechaFin());
        form.setEstado(promocion.getEstado() != null ? promocion.getEstado().name() : null);

        // mapear productos a ids
        Set<Integer> ids = new HashSet<>();
        if (promocion.getProductos() != null) {
            promocion.getProductos().forEach(prod -> {
                // Ajusta getter si tu Producto tiene nombre distinto (ej. getId_producto)
                ids.add(prod.getIdProducto());
            });
        }
        form.setProductoIds(ids);

        model.addAttribute("promocionForm", form);
        model.addAttribute("tipos", Promocion.TipoPromocion.values());
        model.addAttribute("estados", Promocion.EstadoPromocion.values());
        model.addAttribute("productos", productoService.listarTodos());
        return "promocion/form";
    }

    /**
     * Guardar (crear o actualizar).
     * @Transactional para asegurar persistencia de la relación ManyToMany.
     */
    @PostMapping("/guardar")
    @Transactional
    public String guardar(@Valid @ModelAttribute("promocionForm") PromocionForm form,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirect) {

        // validar fechas básicas: fechaInicio <= fechaFin
        if (form.getFechaInicio() != null && form.getFechaFin() != null) {
            if (form.getFechaInicio().isAfter(form.getFechaFin())) {
                bindingResult.rejectValue("fechaInicio", "error.fecha", "La fecha de inicio no puede ser posterior a la fecha fin");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("tipos", Promocion.TipoPromocion.values());
            model.addAttribute("estados", Promocion.EstadoPromocion.values());
            model.addAttribute("productos", productoService.listarTodos());
            return "promocion/form";
        }

        Promocion promocion;
        if (form.getIdPromocion() != null) {
            promocion = promocionService.findById(form.getIdPromocion()).orElse(new Promocion());
        } else {
            promocion = new Promocion();
        }

        promocion.setNombre(form.getNombre());
        promocion.setDescripcion(form.getDescripcion());
        promocion.setTipo(form.getTipo() != null ? Promocion.TipoPromocion.valueOf(form.getTipo()) : null);
        promocion.setFechaInicio(form.getFechaInicio());
        promocion.setFechaFin(form.getFechaFin());
        promocion.setEstado(form.getEstado() != null ? Promocion.EstadoPromocion.valueOf(form.getEstado()) : Promocion.EstadoPromocion.ACTIVA);

        // Asociar productos seleccionados (si existen)
        Set<Producto> productos = new HashSet<>();
        if (form.getProductoIds() != null && !form.getProductoIds().isEmpty()) {
            for (Integer prodId : form.getProductoIds()) {
                productoService.obtenerEntidadPorId(prodId).ifPresent(productos::add);
                // Si prefieres lanzar excepción cuando falta un id, reemplaza with orElseThrow
            }
        }
        promocion.setProductos(productos);

        promocionService.save(promocion);
        redirect.addFlashAttribute("mensaje", "Promoción guardada correctamente");
        return "redirect:/promociones";
    }

    /**
     * Eliminar promoción.
     */
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            promocionService.deleteById(id);
            redirect.addFlashAttribute("mensaje", "Promoción eliminada");
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", "No se pudo eliminar la promoción: " + ex.getMessage());
        }
        return "redirect:/promociones";
    }

    /**
     * Mostrar sólo las promociones activas para la fecha actual.
     */
    @GetMapping("/activas")
    public String activas(Model model) {
        List<Promocion> activas = promocionService.findActivas(LocalDate.now());
        model.addAttribute("promociones", activas);
        return "promocion/list";
    }
}
