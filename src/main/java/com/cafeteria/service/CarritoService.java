package com.cafeteria.service;

import com.cafeteria.dto.CarritoDTO;
import com.cafeteria.dto.ItemCarritoDTO;

public interface CarritoService {
    CarritoDTO obtenerCarrito(String sessionId);
    void agregarItem(String sessionId, Integer idProducto, Integer cantidad);
    void actualizarCantidad(String sessionId, Integer idProducto, Integer cantidad);
    void eliminarItem(String sessionId, Integer idProducto);
    void limpiarCarrito(String sessionId);
}
