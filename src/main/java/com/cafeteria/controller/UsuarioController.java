package com.cafeteria.controller;

import com.cafeteria.dto.UsuarioDTO;
import com.cafeteria.entity.PerfilCliente;
import com.cafeteria.entity.Usuario;
import com.cafeteria.repository.RolRepository;
import com.cafeteria.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {
    
    private final UsuarioService usuarioService;
    private final RolRepository rolRepository;
    
    @GetMapping("/perfil")
    public String mostrarPerfil(Authentication authentication, Model model) {
        String correo = authentication.getName();
        UsuarioDTO usuario = usuarioService.buscarPorCorreo(correo);
        
        model.addAttribute("usuario", usuario);
        
        if ("CLIENTE".equals(usuario.getNombreRol())) {
            PerfilCliente perfil = usuarioService.obtenerPerfilCliente(usuario.getIdUsuario());
            model.addAttribute("perfil", perfil);
        }
        
        return "usuario/perfil";
    }
    
    @PostMapping("/perfil/actualizar")
    public String actualizarPerfil(@Valid @ModelAttribute("usuario") UsuarioDTO usuarioDTO,
                                   BindingResult result,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "usuario/perfil";
        }
        
        try {
            String correo = authentication.getName();
            UsuarioDTO usuarioActual = usuarioService.buscarPorCorreo(correo);
            
            usuarioService.actualizar(usuarioActual.getIdUsuario(), usuarioDTO);
            
            // Si es cliente, actualizar perfil
            if ("CLIENTE".equals(usuarioActual.getNombreRol())) {
                PerfilCliente perfil = new PerfilCliente();
                perfil.setTelefono(usuarioDTO.getTelefono());
                perfil.setDireccion(usuarioDTO.getDireccion());
                usuarioService.actualizarPerfilCliente(usuarioActual.getIdUsuario(), perfil);
            }
            
            redirectAttributes.addFlashAttribute("mensaje", "Perfil actualizado exitosamente");
            return "redirect:/usuario/perfil";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/usuario/perfil";
        }
    }
    
    @GetMapping("/lista")
    @PreAuthorize("hasRole('ADMIN')")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuario/lista";
    }
    
    @GetMapping("/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("usuario", new UsuarioDTO());
        model.addAttribute("roles", rolRepository.findAll());
        return "usuario/formulario";
    }
    
    @GetMapping("/editar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String mostrarFormularioEditar(@PathVariable Integer id, Model model) {
        UsuarioDTO usuario = usuarioService.buscarPorId(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolRepository.findAll());
        return "usuario/formulario";
    }
    
    @PostMapping("/guardar")
    @PreAuthorize("hasRole('ADMIN')")
    public String guardar(@Valid @ModelAttribute("usuario") UsuarioDTO usuarioDTO,
                         BindingResult result,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        if (result.hasErrors()) {
            model.addAttribute("roles", rolRepository.findAll());
            return "usuario/formulario";
        }
        
        try {
            if (usuarioDTO.getIdUsuario() == null) {
                usuarioService.registrar(usuarioDTO);
                redirectAttributes.addFlashAttribute("mensaje", "Usuario creado exitosamente");
            } else {
                usuarioService.actualizar(usuarioDTO.getIdUsuario(), usuarioDTO);
                redirectAttributes.addFlashAttribute("mensaje", "Usuario actualizado exitosamente");
            }
            return "redirect:/usuario/lista";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/usuario/lista";
        }
    }
    
    @PostMapping("/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuario/lista";
    }
    
    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String cambiarEstado(@PathVariable Integer id,
                               @RequestParam Usuario.Estado estado,
                               RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarEstado(id, estado);
            redirectAttributes.addFlashAttribute("mensaje", "Estado actualizado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuario/lista";
    }
}
