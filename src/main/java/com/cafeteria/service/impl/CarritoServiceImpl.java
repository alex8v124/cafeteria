package com.cafeteria.service.impl;

import com.cafeteria.dto.CarritoDTO;
import com.cafeteria.dto.ItemCarritoDTO;
import com.cafeteria.dto.ProductoDTO;
import com.cafeteria.service.CarritoService;
import com.cafeteria.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class CarritoServiceImpl implements CarritoService {
    
    private final ProductoService productoService;
    private final Map<String, CarritoDTO> carritos = new ConcurrentHashMap<>();
    
    @Override
    public CarritoDTO obtenerCarrito(String sessionId) {
        return carritos.computeIfAbsent(sessionId, k -> new CarritoDTO());
    }
    
    @Override
    public void agregarItem(String sessionId, Integer idProducto, Integer cantidad) {
        CarritoDTO carrito = obtenerCarrito(sessionId);
        ProductoDTO producto = productoService.buscarPorId(idProducto);
        
        // Buscar si ya existe el item
        ItemCarritoDTO itemExistente = carrito.getItems().stream()
            .filter(item -> item.getIdProducto().equals(idProducto))
            .findFirst()
            .orElse(null);
        
        if (itemExistente != null) {
            itemExistente.setCantidad(itemExistente.getCantidad() + cantidad);
            itemExistente.setSubtotal(itemExistente.getPrecio().multiply(BigDecimal.valueOf(itemExistente.getCantidad())));
        } else {
            ItemCarritoDTO nuevoItem = new ItemCarritoDTO();
            nuevoItem.setIdProducto(producto.getIdProducto());
            nuevoItem.setNombre(producto.getNombre());
            nuevoItem.setDescripcion(producto.getDescripcion());
            nuevoItem.setPrecio(producto.getPrecio());
            nuevoItem.setCantidad(cantidad);
            nuevoItem.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            nuevoItem.setImagenUrl(producto.getImagenUrl());
            carrito.getItems().add(nuevoItem);
        }
        
        calcularTotales(carrito);
    }
    
    @Override
    public void actualizarCantidad(String sessionId, Integer idProducto, Integer cantidad) {
        CarritoDTO carrito = obtenerCarrito(sessionId);
        
        carrito.getItems().stream()
            .filter(item -> item.getIdProducto().equals(idProducto))
            .findFirst()
            .ifPresent(item -> {
                item.setCantidad(cantidad);
                item.setSubtotal(item.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            });
        
        calcularTotales(carrito);
    }
    
    @Override
    public void eliminarItem(String sessionId, Integer idProducto) {
        CarritoDTO carrito = obtenerCarrito(sessionId);
        carrito.getItems().removeIf(item -> item.getIdProducto().equals(idProducto));
        calcularTotales(carrito);
    }
    
    @Override
    public void limpiarCarrito(String sessionId) {
        carritos.remove(sessionId);
    }
    
    private void calcularTotales(CarritoDTO carrito) {
        BigDecimal subtotal = carrito.getItems().stream()
            .map(ItemCarritoDTO::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal impuestos = subtotal.multiply(BigDecimal.valueOf(0.18)); // 18% IGV
        BigDecimal total = subtotal.add(impuestos);
        
        carrito.setSubtotal(subtotal);
        carrito.setImpuestos(impuestos);
        carrito.setTotal(total);
        carrito.setCantidadItems(carrito.getItems().size());
    }
}
