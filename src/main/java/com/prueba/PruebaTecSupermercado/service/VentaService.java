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
    public List<VentaDTO> TraerVentas() {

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
        return null;
    }

    //Eliminar Venta
    @Override
    public void eliminarVenta(Long id) {

    }
}

