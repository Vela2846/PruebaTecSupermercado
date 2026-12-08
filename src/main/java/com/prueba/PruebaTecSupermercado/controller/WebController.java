package com.prueba.PruebaTecSupermercado.controller;

import com.prueba.PruebaTecSupermercado.dto.DetalleVentaDTO;
import com.prueba.PruebaTecSupermercado.dto.ProductoDTO;
import com.prueba.PruebaTecSupermercado.dto.SucursalDTO;
import com.prueba.PruebaTecSupermercado.dto.VentaDTO;
import com.prueba.PruebaTecSupermercado.service.IProductoService;
import com.prueba.PruebaTecSupermercado.service.ISucursalService;
import com.prueba.PruebaTecSupermercado.service.IVentaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class WebController {

    private final IProductoService productoService;
    private final ISucursalService sucursalService;
    private final IVentaService ventaService;

    public WebController(IProductoService productoService,
                         ISucursalService sucursalService,
                         IVentaService ventaService) {
        this.productoService = productoService;
        this.sucursalService = sucursalService;
        this.ventaService = ventaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        List<ProductoDTO> productos = productoService.TraerProducto();
        List<SucursalDTO> sucursales = sucursalService.TraerSucursal();
        List<VentaDTO> ventas = ventaService.traerVentas();

        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("totalSucursales", sucursales.size());
        model.addAttribute("totalVentas", ventas.size());
        model.addAttribute("ventasRecientes", ventas.stream().limit(5).toList());
        return "index";
    }

    @GetMapping("/productos")
    public String productos(Model model) {
        model.addAttribute("productos", productoService.TraerProducto());
        return "productos";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProducto(Model model) {
        model.addAttribute("producto", new ProductoDTO());
        model.addAttribute("titulo", "Agregar producto");
        return "producto-form";
    }

    @GetMapping("/productos/{id}/editar")
    public String editarProducto(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        ProductoDTO producto = productoService.TraerProducto().stream()
                .filter(item -> Objects.equals(item.getId(), id))
                .findFirst()
                .orElse(null);
        if (producto == null) {
            redirect.addFlashAttribute("error", "No se encontró el producto.");
            return "redirect:/productos";
        }
        model.addAttribute("producto", producto);
        model.addAttribute("titulo", "Editar producto");
        return "producto-form";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@ModelAttribute ProductoDTO producto, RedirectAttributes redirect) {
        if (producto.getId() == null) {
            productoService.crearProducto(producto);
            redirect.addFlashAttribute("mensaje", "Producto agregado correctamente.");
        } else {
            productoService.actualizarProducto(producto.getId(), producto);
            redirect.addFlashAttribute("mensaje", "Producto actualizado correctamente.");
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/{id}/eliminar")
    public String eliminarProducto(@PathVariable Long id, RedirectAttributes redirect) {
        productoService.eliminarProducto(id);
        redirect.addFlashAttribute("mensaje", "Producto eliminado correctamente.");
        return "redirect:/productos";
    }

    @GetMapping("/sucursales")
    public String sucursales(Model model) {
        model.addAttribute("sucursales", sucursalService.TraerSucursal());
        return "sucursales";
    }

    @GetMapping("/sucursales/nueva")
    public String nuevaSucursal(Model model) {
        model.addAttribute("sucursal", new SucursalDTO());
        model.addAttribute("titulo", "Agregar sucursal");
        return "sucursal-form";
    }

    @GetMapping("/sucursales/{id}/editar")
    public String editarSucursal(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        SucursalDTO sucursal = sucursalService.TraerSucursal().stream()
                .filter(item -> Objects.equals(item.getId(), id))
                .findFirst()
                .orElse(null);
        if (sucursal == null) {
            redirect.addFlashAttribute("error", "No se encontró la sucursal.");
            return "redirect:/sucursales";
        }
        model.addAttribute("sucursal", sucursal);
        model.addAttribute("titulo", "Editar sucursal");
        return "sucursal-form";
    }

    @PostMapping("/sucursales/guardar")
    public String guardarSucursal(@ModelAttribute SucursalDTO sucursal, RedirectAttributes redirect) {
        if (sucursal.getId() == null) {
            sucursalService.crearSucursal(sucursal);
            redirect.addFlashAttribute("mensaje", "Sucursal agregada correctamente.");
        } else {
            sucursalService.actualizarSucursal(sucursal.getId(), sucursal);
            redirect.addFlashAttribute("mensaje", "Sucursal actualizada correctamente.");
        }
        return "redirect:/sucursales";
    }

    @PostMapping("/sucursales/{id}/eliminar")
    public String eliminarSucursal(@PathVariable Long id, RedirectAttributes redirect) {
        sucursalService.eliminarSucursal(id);
        redirect.addFlashAttribute("mensaje", "Sucursal eliminada correctamente.");
        return "redirect:/sucursales";
    }

    @GetMapping("/ventas")
    public String ventas(Model model) {
        model.addAttribute("ventas", ventaService.traerVentas());
        return "ventas";
    }

    @GetMapping("/ventas/nueva")
    public String nuevaVenta(Model model) {
        model.addAttribute("sucursales", sucursalService.TraerSucursal());
        model.addAttribute("productos", productoService.TraerProducto());
        model.addAttribute("hoy", LocalDate.now());
        return "venta-form";
    }

    @PostMapping("/ventas/crear")
    @Transactional
    public String crearVenta(@RequestParam Long idSucursal,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                             @RequestParam String estado,
                             @RequestParam("productoId") List<Long> productoIds,
                             @RequestParam("cantidad") List<Integer> cantidades,
                             RedirectAttributes redirect) {
        if (productoIds.isEmpty() || productoIds.size() != cantidades.size()) {
            redirect.addFlashAttribute("error", "Agrega al menos un producto con una cantidad válida.");
            return "redirect:/ventas/nueva";
        }

        Map<Long, ProductoDTO> catalogo = productoService.TraerProducto().stream()
                .collect(Collectors.toMap(ProductoDTO::getId, Function.identity()));
        Map<Long, Integer> cantidadesTotales = new HashMap<>();
        List<DetalleVentaDTO> detalles = new ArrayList<>();
        double total = 0;

        for (int i = 0; i < productoIds.size(); i++) {
            ProductoDTO producto = catalogo.get(productoIds.get(i));
            Integer cantidad = cantidades.get(i);
            if (producto == null || cantidad == null || cantidad < 1) {
                redirect.addFlashAttribute("error", "Revisa los productos y sus cantidades.");
                return "redirect:/ventas/nueva";
            }
            cantidadesTotales.merge(producto.getId(), cantidad, Integer::sum);
            detalles.add(DetalleVentaDTO.builder()
                    .nombreProducto(producto.getNombre())
                    .cantProducto(cantidad)
                    .precio(producto.getPrecio())
                    .build());
            total += producto.getPrecio() * cantidad;
        }

        for (Map.Entry<Long, Integer> item : cantidadesTotales.entrySet()) {
            ProductoDTO producto = catalogo.get(item.getKey());
            if (item.getValue() > producto.getCantidad()) {
                redirect.addFlashAttribute("error", "No hay suficiente existencia de " + producto.getNombre() + ".");
                return "redirect:/ventas/nueva";
            }
        }

        VentaDTO solicitud = VentaDTO.builder()
                .fecha(fecha)
                .estado(estado)
                .idSucursal(idSucursal)
                .detalle(detalles)
                .total(total)
                .build();
        ventaService.crearVenta(solicitud);

        for (Map.Entry<Long, Integer> item : cantidadesTotales.entrySet()) {
            ProductoDTO producto = catalogo.get(item.getKey());
            producto.setCantidad(producto.getCantidad() - item.getValue());
            productoService.actualizarProducto(producto.getId(), producto);
        }

        redirect.addFlashAttribute("mensaje", "Venta registrada y existencias actualizadas.");
        return "redirect:/ventas";
    }
}
