package com.prueba.PruebaTecSupermercado.service;

import com.prueba.PruebaTecSupermercado.dto.DetalleVentaDTO;
import com.prueba.PruebaTecSupermercado.dto.VentaDTO;
import com.prueba.PruebaTecSupermercado.mapper.Mapper;
import com.prueba.PruebaTecSupermercado.model.DetalleVenta;
import com.prueba.PruebaTecSupermercado.model.Producto;
import com.prueba.PruebaTecSupermercado.model.Sucursal;
import com.prueba.PruebaTecSupermercado.model.Venta;
import com.prueba.PruebaTecSupermercado.repository.ProductoRepository;
import com.prueba.PruebaTecSupermercado.repository.SucursalRepository;
import com.prueba.PruebaTecSupermercado.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class VentaService implements IVentaService {

    @Autowired
    private VentaRepository ventaRepo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private SucursalRepository sucursalRepo;

    //Lista de ventas
    @Override
    public List<VentaDTO> traerVentas() {

        // Obtiene todas las ventas guardadas.
        List<Venta> ventas = ventaRepo.findAll();

        // Prepara la lista de ventas convertidas a DTO.
        List<VentaDTO> ventasDTO = new ArrayList<>();
        VentaDTO dto;

        // Convierte cada venta y la agrega al resultado.
        for (Venta v : ventas) {
             dto = Mapper.toDTO(v);
            ventasDTO.add(dto);
        }

        return ventasDTO;
    }

    // Crea una venta con su sucursal y sus productos.
    @Override
    public VentaDTO crearVenta(VentaDTO ventaDto) {
        // 1. Verifica que la solicitud tenga los datos necesarios.
        if (ventaDto == null) throw new RuntimeException("VentaDto es null");
        if (ventaDto.getIdSucursal() == null) throw new RuntimeException("Debe indicar la sucursal");
        if (ventaDto.getDetalle() == null || ventaDto.getDetalle().isEmpty())
            throw new RuntimeException("Debe incluir al menos un producto");

        // 2. Busca la sucursal indicada en la solicitud.
        Sucursal suc = sucursalRepo.findById(ventaDto.getIdSucursal()).orElse(null);
        if (suc == null)
            throw new RuntimeException("Sucursal no encontrada");

        // 3. Crea la venta y copia sus datos principales.
        Venta vent = new Venta();
        vent.setFecha(ventaDto.getFecha());
        vent.setEstado(ventaDto.getEstado());
        vent.setSucursal(suc);
        vent.setTotal(ventaDto.getTotal());

        // 4. Prepara la lista que guardará los productos de la venta.
        List<DetalleVenta> detalles = new ArrayList<>();

        // 5. Recorre los productos para crear sus detalles de venta.
        for (DetalleVentaDTO deDto : ventaDto.getDetalle()) {
            // 5.1. Busca el producto; si no existe, detiene el proceso.
            Producto p = productoRepo.findByNombre(deDto.getNombreProducto()).orElse(null);
            if (p == null) throw new RuntimeException("Producto no encontrado: " + deDto.getNombreProducto());

            // 5.2. Crea el detalle y relaciona el producto con la venta.
            DetalleVenta detalleVent = new DetalleVenta();
            detalleVent.setProducto(p);
            detalleVent.setPrecioUnitario(deDto.getPrecio());
            detalleVent.setCantidad(deDto.getCantProducto());
            detalleVent.setVenta(vent);

            // 5.3. Agrega el detalle a la lista de la venta.
            detalles.add(detalleVent);
        }

        // 6. Asocia todos los detalles con la venta.
        vent.setDetalle(detalles);

        // 7. Guarda la venta en la base de datos.
        vent = ventaRepo.save(vent);

        // 8. Convierte la venta guardada al formato de respuesta.
        VentaDTO ventaSalida = Mapper.toDTO(vent);

        return ventaSalida;
    }

    //Actualizar Venta
    @Override
    public VentaDTO actualizarVenta(Long id, VentaDTO ventaDTO) {

        // 1. Busca la venta que se quiere actualizar.
        Venta v = ventaRepo.findById(id).orElse(null);
        // 2. Si no existe, detiene el proceso con un error.
        if (v == null) throw new RuntimeException("Venta no encontrada");

        // 3. Actualiza la fecha solo si se recibió una nueva.
        if (ventaDTO.getFecha() != null){
            v.setFecha(ventaDTO.getFecha());
        }

        // 4. Actualiza el estado solo si se recibió uno nuevo.
        if (ventaDTO.getEstado() != null){
            v.setEstado(ventaDTO.getEstado());
        }

        // 5. Actualiza el total solo si se recibió uno nuevo.
        if (ventaDTO.getTotal() != null){
            v.setTotal(ventaDTO.getTotal());
        }

        // 6. Si se indicó otra sucursal, la busca y valida que exista.
        if(ventaDTO.getIdSucursal() != null){
            Sucursal suc = sucursalRepo.findById(ventaDTO.getIdSucursal()).orElse(null);
            if (suc == null) throw new RuntimeException("Sucursal no encontrada");
            v.setSucursal(suc);
        }

        // 7. Guarda los cambios de la venta.
        ventaRepo.save(v);

        // 8. Convierte la venta actualizada al formato de respuesta.
        VentaDTO ventaSalida = Mapper.toDTO(v);

        // 9. Devuelve la información actualizada.
        return ventaSalida;
    }

    //Eliminar Venta
    @Override
    public void eliminarVenta(Long id) {

        Venta v = ventaRepo.findById(id).orElse(null);
        if (v == null) throw new RuntimeException("Venta no encontrada");
        ventaRepo.delete(v);

    }
}

