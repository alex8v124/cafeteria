package com.cafeteria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Set;

public class PromocionForm {
    private Integer idPromocion;

    @NotBlank(message = "Nombre es requerido")
    private String nombre;

    private String descripcion;

    @NotNull(message = "Tipo es requerido")
    private String tipo; // DESCUENTO, COMBO, DOS_POR_UNO

    @NotNull(message = "Fecha inicio es requerida")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaInicio;

    @NotNull(message = "Fecha fin es requerida")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFin;

    @NotNull(message = "Estado es requerido")
    private String estado; // ACTIVA, INACTIVA

    // ids de productos seleccionados en el formulario (multi-select)
    private Set<Integer> productoIds;

    // getters y setters
    // (puedes generar con Lombok si prefieres)
    public Integer getIdPromocion() { return idPromocion; }
    public void setIdPromocion(Integer idPromocion) { this.idPromocion = idPromocion; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Set<Integer> getProductoIds() { return productoIds; }
    public void setProductoIds(Set<Integer> productoIds) { this.productoIds = productoIds; }
}
