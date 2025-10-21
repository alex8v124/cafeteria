package com.cafeteria.controller;

import com.cafeteria.entity.Usuario;
import com.cafeteria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {
    
    private final UsuarioRepository usuarioRepository;
    
    @GetMapping({"/", "/index"})
    public String index() {
        return "index";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        String correo = authentication.getName();
        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);
        
        if (usuario == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("usuario", usuario);
        
        String rol = usuario.getRol().getNombre();
        switch (rol) {
            case "ADMIN":
                return "redirect:/admin/dashboard";
            case "EMPLEADO":
                return "redirect:/empleado/dashboard";
            case "CLIENTE":
                return "redirect:/";
            default:
                return "redirect:/";
        }
    }
}
