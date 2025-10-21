package com.cafeteria.service.impl;

import com.cafeteria.dto.ProductoDTO;
import com.cafeteria.entity.Categoria;
import com.cafeteria.entity.Inventario;
import com.cafeteria.entity.Producto;
import com.cafeteria.repository.CategoriaRepository;
import com.cafeteria.repository.InventarioRepository;
import com.cafeteria.repository.ProductoRepository;
import com.cafeteria.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InventarioRepository inventarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> listarTodos() {
        return productoRepository.findAll().stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> listarActivos() {
        return productoRepository.findAllActivos().stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> listarPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoria(idCategoria).stream()
            .map(this::convertirADTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO buscarPorId(Integer id) {
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return convertirADTO(producto);
    }

    @Override
    @Transactional
    public ProductoDTO crear(ProductoDTO productoDTO) {
        System.out.println("[v0] Creando producto: " + productoDTO.getNombre());
        System.out.println("[v0] Precio: " + productoDTO.getPrecio());
        System.out.println("[v0] Categoría ID: " + productoDTO.getIdCategoria());

        Producto producto = new Producto();
        producto.setNombre(productoDTO.getNombre());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setImpuesto(productoDTO.getImpuesto() != null ? productoDTO.getImpuesto() : BigDecimal.ZERO);
        producto.setEstado(Producto.Estado.ACTIVO);
        producto.setImagenUrl(productoDTO.getImagenUrl());

        if (productoDTO.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(productoDTO.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            producto.setCategoria(categoria);
        }

        Producto guardado = productoRepository.save(producto);
        System.out.println("[v0] Producto guardado con ID: " + guardado.getIdProducto());

        // Crear inventario inicial
        Inventario inventario = new Inventario();
        inventario.setProducto(guardado);
        inventario.setCantidadActual(productoDTO.getCantidadActual() != null ? productoDTO.getCantidadActual() : 0);
        inventario.setStockMinimo(productoDTO.getStockMinimo() != null ? productoDTO.getStockMinimo() : 10);
        inventario.setUnidadMedida(productoDTO.getUnidadMedida() != null ? productoDTO.getUnidadMedida() : "unidad");
        inventarioRepository.save(inventario);
        System.out.println("[v0] Inventario creado para producto ID: " + guardado.getIdProducto());

        return convertirADTO(guardado);
    }

    @Override
    @Transactional
    public ProductoDTO actualizar(Integer id, ProductoDTO productoDTO) {
        System.out.println("[v0] Actualizando producto ID: " + id);
        System.out.println("[v0] Nuevo nombre: " + productoDTO.getNombre());

        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setNombre(productoDTO.getNombre());
        producto.setDescripcion(productoDTO.getDescripcion());
        producto.setPrecio(productoDTO.getPrecio());
        producto.setImpuesto(productoDTO.getImpuesto() != null ? productoDTO.getImpuesto() : BigDecimal.ZERO);
        producto.setImagenUrl(productoDTO.getImagenUrl());

        if (productoDTO.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(productoDTO.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            producto.setCategoria(categoria);
        }

        if (productoDTO.getEstado() != null) {
            producto.setEstado(productoDTO.getEstado());
        }

        Producto actualizado = productoRepository.save(producto);
        System.out.println("[v0] Producto actualizado exitosamente");

        // Actualizar inventario si existe
        inventarioRepository.findByProducto_IdProducto(id).ifPresent(inventario -> {
            if (productoDTO.getCantidadActual() != null) {
                inventario.setCantidadActual(productoDTO.getCantidadActual());
            }
            if (productoDTO.getStockMinimo() != null) {
                inventario.setStockMinimo(productoDTO.getStockMinimo());
            }
            if (productoDTO.getUnidadMedida() != null) {
                inventario.setUnidadMedida(productoDTO.getUnidadMedida());
            }
            inventarioRepository.save(inventario);
            System.out.println("[v0] Inventario actualizado");
        });

        return convertirADTO(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (!productoRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado");
        }
        productoRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer id, Producto.Estado estado) {
        Producto producto = productoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        producto.setEstado(estado);
        productoRepository.save(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> obtenerEntidadPorId(Integer id) {
        return productoRepository.findById(id);
    }

    private ProductoDTO convertirADTO(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setIdProducto(producto.getIdProducto());
        dto.setNombre(producto.getNombre());
        dto.setDescripcion(producto.getDescripcion());
        dto.setPrecio(producto.getPrecio());
        dto.setImpuesto(producto.getImpuesto());
        dto.setEstado(producto.getEstado());
        dto.setImagenUrl(producto.getImagenUrl());

        if (producto.getCategoria() != null) {
            dto.setIdCategoria(producto.getCategoria().getIdCategoria());
            dto.setNombreCategoria(producto.getCategoria().getNombre());
        }

        // Incluir datos de inventario
        if (producto.getInventario() != null) {
            dto.setCantidadActual(producto.getInventario().getCantidadActual());
            dto.setStockMinimo(producto.getInventario().getStockMinimo());
            dto.setUnidadMedida(producto.getInventario().getUnidadMedida());
        }

        return dto;
    }
}
