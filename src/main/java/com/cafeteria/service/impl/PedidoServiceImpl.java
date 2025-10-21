package com.cafeteria.service.impl;

import com.cafeteria.dto.DetallePedidoDTO;
import com.cafeteria.dto.PedidoDTO;
import com.cafeteria.entity.*;
import com.cafeteria.repository.*;
import com.cafeteria.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {
    
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final InventarioRepository inventarioRepository;
    
    @Override
    @Transactional(readOnly = true)
    public List<PedidoDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPorUsuario(Integer idUsuario) {
        return pedidoRepository.findByUsuario_IdUsuarioOrderByFechaDesc(idUsuario).stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPorEstado(Pedido.EstadoPedido estado) {
        return pedidoRepository.findByEstadoOrderByFechaDesc(estado).stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        return pedidoRepository.findByFechaBetween(inicio, fin).stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public PedidoDTO buscarPorId(Integer id) {
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        return convertirADTO(pedido);
    }
    
    @Override
    @Transactional
    public PedidoDTO crear(PedidoDTO pedidoDTO) {
        Usuario usuario = usuarioRepository.findById(pedidoDTO.getIdUsuario())
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(Pedido.EstadoPedido.PENDIENTE);
        pedido.setTipoEntrega(pedidoDTO.getTipoEntrega());
        
        if (pedidoDTO.getAtendidoPor() != null) {
            Usuario empleado = usuarioRepository.findById(pedidoDTO.getAtendidoPor())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            pedido.setAtendidoPor(empleado);
        }
        
        BigDecimal total = BigDecimal.ZERO;
        
        for (DetallePedidoDTO detalleDTO : pedidoDTO.getDetalles()) {
            Producto producto = productoRepository.findById(detalleDTO.getIdProducto())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
            
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(detalleDTO.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(detalleDTO.getCantidad())));
            
            pedido.getDetalles().add(detalle);
            total = total.add(detalle.getSubtotal());
            
            // Descontar del inventario
            inventarioRepository.findByProducto_IdProducto(producto.getIdProducto()).ifPresent(inv -> {
                inv.setCantidadActual(inv.getCantidadActual() - detalleDTO.getCantidad());
                inventarioRepository.save(inv);
            });
        }
        
        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);
        
        return convertirADTO(guardado);
    }
    
    @Override
    @Transactional
    public PedidoDTO cambiarEstado(Integer id, Pedido.EstadoPedido estado) {
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        pedido.setEstado(estado);
        Pedido actualizado = pedidoRepository.save(pedido);
        return convertirADTO(actualizado);
    }
    
    @Override
    @Transactional
    public void cancelar(Integer id) {
        cambiarEstado(id, Pedido.EstadoPedido.CANCELADO);
    }
    
    private PedidoDTO convertirADTO(Pedido pedido) {
        PedidoDTO dto = new PedidoDTO();
        dto.setIdPedido(pedido.getIdPedido());
        dto.setIdUsuario(pedido.getUsuario().getIdUsuario());
        dto.setNombreCliente(pedido.getUsuario().getNombre() + " " + pedido.getUsuario().getApellido());
        
        if (pedido.getAtendidoPor() != null) {
            dto.setAtendidoPor(pedido.getAtendidoPor().getIdUsuario());
            dto.setNombreEmpleado(pedido.getAtendidoPor().getNombre() + " " + pedido.getAtendidoPor().getApellido());
        }
        
        dto.setFecha(pedido.getFecha());
        dto.setEstado(pedido.getEstado());
        dto.setTotal(pedido.getTotal());
        dto.setTipoEntrega(pedido.getTipoEntrega());
        
        List<DetallePedidoDTO> detalles = pedido.getDetalles().stream()
            .map(detalle -> {
                DetallePedidoDTO detalleDTO = new DetallePedidoDTO();
                detalleDTO.setIdDetalle(detalle.getIdDetalle());
                detalleDTO.setIdProducto(detalle.getProducto().getIdProducto());
                detalleDTO.setNombreProducto(detalle.getProducto().getNombre());
                detalleDTO.setCantidad(detalle.getCantidad());
                detalleDTO.setPrecioUnitario(detalle.getPrecioUnitario());
                detalleDTO.setSubtotal(detalle.getSubtotal());
                return detalleDTO;
            })
            .collect(Collectors.toList());
        
        dto.setDetalles(detalles);
        return dto;
    }
}
