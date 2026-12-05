package com.prueba.PruebaTecSupermercado.service;

import com.prueba.PruebaTecSupermercado.dto.ProductoDTO;

import java.util.List;

public interface IProductoService {
    List<ProductoDTO> TraerProducto ();
    ProductoDTO crearProducto (ProductoDTO productoDTO);
    ProductoDTO actualizarProducto (Long id, ProductoDTO productoDTO);
    void eliminarProducto(Long id);
}
