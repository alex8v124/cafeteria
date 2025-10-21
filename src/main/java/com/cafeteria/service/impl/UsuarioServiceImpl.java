package com.cafeteria.service.impl;

import com.cafeteria.dto.UsuarioDTO;
import com.cafeteria.entity.PerfilCliente;
import com.cafeteria.entity.Rol;
import com.cafeteria.entity.Usuario;
import com.cafeteria.repository.PerfilClienteRepository;
import com.cafeteria.repository.RolRepository;
import com.cafeteria.repository.UsuarioRepository;
import com.cafeteria.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {
    
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PerfilClienteRepository perfilClienteRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return convertirADTO(usuario);
    }
    
    @Override
    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorCorreo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return convertirADTO(usuario);
    }
    
    @Override
    @Transactional
    public UsuarioDTO registrar(UsuarioDTO usuarioDTO) {
        // Validar que el correo no exista
        if (usuarioRepository.existsByCorreo(usuarioDTO.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }
        
        Usuario usuario = new Usuario();
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setApellido(usuarioDTO.getApellido());
        usuario.setCorreo(usuarioDTO.getCorreo());
        usuario.setContrasena(passwordEncoder.encode(usuarioDTO.getContrasena()));
        usuario.setEstado(Usuario.Estado.ACTIVO);
        usuario.setFechaCreacion(LocalDateTime.now());
        
        // Asignar rol (por defecto CLIENTE si no se especifica)
        Integer idRol = usuarioDTO.getIdRol() != null ? usuarioDTO.getIdRol() : 3;
        Rol rol = rolRepository.findById(idRol)
            .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        usuario.setRol(rol);
        
        Usuario guardado = usuarioRepository.save(usuario);
        
        // Si es cliente, crear perfil
        if ("CLIENTE".equals(rol.getNombre())) {
            PerfilCliente perfil = new PerfilCliente();
            perfil.setUsuario(guardado);
            perfil.setTelefono(usuarioDTO.getTelefono());
            perfil.setDireccion(usuarioDTO.getDireccion());
            perfil.setPuntosFidelizacion(0);
            perfilClienteRepository.save(perfil);
        }
        
        return convertirADTO(guardado);
    }
    
    @Override
    @Transactional
    public UsuarioDTO actualizar(Integer id, UsuarioDTO usuarioDTO) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setApellido(usuarioDTO.getApellido());
        
        // Solo actualizar contraseña si se proporciona una nueva
        if (usuarioDTO.getContrasena() != null && !usuarioDTO.getContrasena().isEmpty()) {
            usuario.setContrasena(passwordEncoder.encode(usuarioDTO.getContrasena()));
        }
        
        // Solo admin puede cambiar rol y estado
        if (usuarioDTO.getIdRol() != null) {
            Rol rol = rolRepository.findById(usuarioDTO.getIdRol())
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            usuario.setRol(rol);
        }
        
        if (usuarioDTO.getEstado() != null) {
            usuario.setEstado(usuarioDTO.getEstado());
        }
        
        Usuario actualizado = usuarioRepository.save(usuario);
        return convertirADTO(actualizado);
    }
    
    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void cambiarEstado(Integer id, Usuario.Estado estado) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        usuario.setEstado(estado);
        usuarioRepository.save(usuario);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerfilCliente obtenerPerfilCliente(Integer idUsuario) {
        return perfilClienteRepository.findByUsuario_IdUsuario(idUsuario)
            .orElse(null);
    }
    
    @Override
    @Transactional
    public PerfilCliente actualizarPerfilCliente(Integer idUsuario, PerfilCliente perfil) {
        PerfilCliente existente = perfilClienteRepository.findByUsuario_IdUsuario(idUsuario)
            .orElseThrow(() -> new RuntimeException("Perfil no encontrado"));
        
        existente.setTelefono(perfil.getTelefono());
        existente.setDireccion(perfil.getDireccion());
        
        return perfilClienteRepository.save(existente);
    }
    
    private UsuarioDTO convertirADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setIdUsuario(usuario.getIdUsuario());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setCorreo(usuario.getCorreo());
        dto.setEstado(usuario.getEstado());
        dto.setIdRol(usuario.getRol().getIdRol());
        dto.setNombreRol(usuario.getRol().getNombre());
        
        // Si tiene perfil de cliente, incluir datos
        if (usuario.getPerfilCliente() != null) {
            dto.setTelefono(usuario.getPerfilCliente().getTelefono());
            dto.setDireccion(usuario.getPerfilCliente().getDireccion());
            dto.setPuntosFidelizacion(usuario.getPerfilCliente().getPuntosFidelizacion());
        }
        
        return dto;
    }
}
