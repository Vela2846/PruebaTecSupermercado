package com.prueba.PruebaTecSupermercado.controller;
import com.prueba.PruebaTecSupermercado.dto.ProductoDTO;
import com.prueba.PruebaTecSupermercado.service.IProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Controller
@RequestMapping ("/api/productos") // Ruta base de las operaciones de productos.
public class ProductoController {

    // Spring asigna aquí el servicio que contiene la lógica de productos.
    @Autowired
    private IProductoService productoService;

    // Esta consulta responda a una petición GET.
    @GetMapping
    public ResponseEntity<List<ProductoDTO>> traerProductos(){
        // Obtiene los productos del servicio y responde con HTTP 200.
        return ResponseEntity.ok(productoService.TraerProducto());
    }

    // Recibe un producto por POST y devuelve el producto creado con HTTP 201.
    @PostMapping
    public ResponseEntity<ProductoDTO> crearProducto(@RequestBody ProductoDTO dto){
        // Pide al servicio que cree y guarde el producto.
        ProductoDTO creado = productoService.crearProducto(dto);

        // Revisa la ruta: falta "/" antes del ID en la URI.
        return ResponseEntity.created(URI.create("/api/productos" + creado.getId())).body(creado);
    }

    // Recibe el ID por la ruta y los nuevos datos en el cuerpo de la petición.
    @PutMapping ("/{id}")
    public ResponseEntity<ProductoDTO> actualizarProducto (@PathVariable Long id,
                                                           @RequestBody ProductoDTO dto){
        // Actualiza el producto y devuelve el resultado con HTTP 200.
        return ResponseEntity.ok(productoService.actualizarProducto(id, dto));
    }

    // Elimina el producto indicado y responde sin contenido (HTTP 204).
    @DeleteMapping ("/{id}")
    public ResponseEntity<ProductoDTO> eliminarProducto (@PathVariable Long id){
        // 1. Pide al servicio que elimine el producto con ese ID.
        productoService.eliminarProducto(id);

        // 2. Confirma que terminó correctamente, sin devolver un cuerpo.
        return ResponseEntity.noContent().build();
    }
}
