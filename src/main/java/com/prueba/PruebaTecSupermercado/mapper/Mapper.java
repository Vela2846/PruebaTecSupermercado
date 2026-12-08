package com.prueba.PruebaTecSupermercado.mapper;

import com.prueba.PruebaTecSupermercado.dto.DetalleVentaDTO;
import com.prueba.PruebaTecSupermercado.dto.ProductoDTO;
import com.prueba.PruebaTecSupermercado.dto.SucursalDTO;
import com.prueba.PruebaTecSupermercado.dto.VentaDTO;
import com.prueba.PruebaTecSupermercado.model.Producto;
import com.prueba.PruebaTecSupermercado.model.Sucursal;
import com.prueba.PruebaTecSupermercado.model.Venta;

import java.util.stream.Collectors;

// Convierte las entidades del modelo en DTOs.
public class Mapper {

    // Convierte un Producto en ProductoDTO.
    public static ProductoDTO toDTO(Producto p) {

        if (p == null){ return null;}

        return ProductoDTO.builder()
                .id(p.getId())
                .nombre(p.getNombre())
                .categoria(p.getCategoria())
                .precio(p.getPrecio())
                .cantidad(p.getCantidad())
                .build();
    }

    // Convierte una Sucursal en SucursalDTO.
    public static SucursalDTO toDTO(Sucursal s) {
        if (s == null) return null;

        return SucursalDTO.builder()
                .id(s.getId())
                .nombre(s.getNombre())
                .direccion(s.getDireccion())
                .build();
    }

    // Convierte una Venta y sus detalles en VentaDTO.
    public static VentaDTO toDTO(Venta venta) {
        if (venta == null) return null;

        // Convierte cada detalle y calcula su subtotal.
        var detalle = venta.getDetalle().stream().map(det ->
                DetalleVentaDTO.builder()
                        .id(det.getProducto().getId())
                        .nombreProducto(det.getProducto().getNombre())
                        .cantProducto(det.getCantidad())
                        .precio(det.getPrecioUnitario())
                        .subtotal(det.getPrecioUnitario() * det.getCantidad())
                        .build()
        ).collect(Collectors.toList());

        // Suma los subtotales para obtener el total de la venta.
        var total = detalle.stream()
                .map(DetalleVentaDTO::getSubtotal)
                .reduce(0.0, Double::sum);

        return VentaDTO.builder()
                .id(venta.getId())
                .fecha(venta.getFecha())
                .idSucursal(venta.getSucursal().getId())
                .estado(venta.getEstado())
                .detalle(detalle)
                .total(total)
                .build();
    }


}

