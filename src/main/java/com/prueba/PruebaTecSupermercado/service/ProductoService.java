package com.prueba.PruebaTecSupermercado.service;

import com.prueba.PruebaTecSupermercado.dto.ProductoDTO;
import com.prueba.PruebaTecSupermercado.mapper.Mapper;
import com.prueba.PruebaTecSupermercado.model.Producto;
import com.prueba.PruebaTecSupermercado.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.prueba.PruebaTecSupermercado.exception.NotFoundException;

import java.util.List;

@Service
public class ProductoService implements IProductoService{

    @Autowired
    private ProductoRepository repo;

    //Lista de productos
    @Override
    public List<ProductoDTO> TraerProducto() {
        return repo.findAll().stream()
                .map(Mapper::toDTO)
                .toList();
    }

    //Crear producto
    @Override
    public ProductoDTO crearProducto(ProductoDTO productoDTO) {
        var prod = Producto.builder()
                .nombre(productoDTO.getNombre())
                .categoria(productoDTO.getCategoria())
                .precio(productoDTO.getPrecio())
                .cantidad(productoDTO.getCantidad())
                .build();

        return Mapper.toDTO(repo.save(prod));
    }

    //Actualizar productos
    @Override
    public ProductoDTO actualizarProducto(Long id, ProductoDTO productoDTO) {

        //Buscar producto, si existe
        Producto prod = repo.findById(id)
        .orElseThrow(() -> new NotFoundException("Producto no encontrado"));

        prod.setNombre(productoDTO.getNombre());
        prod.setCategoria(productoDTO.getCategoria());
        prod.setPrecio(productoDTO.getPrecio());
        prod.setCantidad(productoDTO.getCantidad());

        return Mapper.toDTO(repo.save(prod));
    }

    //Eliminar producto
    @Override
    public void eliminarProducto(Long id) {

        if (!repo.existsById(id)) {
            throw  new NotFoundException("Producto no encontrado para eliminar");
        }
        repo.deleteById(id);

    }
}
