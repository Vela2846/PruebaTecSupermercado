package com.prueba.PruebaTecSupermercado.controller;
import com.prueba.PruebaTecSupermercado.dto.SucursalDTO;
import com.prueba.PruebaTecSupermercado.service.ISucursalService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Controller
@RequestMapping ("/api/sucursal")
public class SucursalController {

    @Autowired
    private ISucursalService sucursalService;

    @GetMapping
    public ResponseEntity<List<SucursalDTO>> traerSucursal () {
        return ResponseEntity.ok(sucursalService.TraerSucursal());
    }

    @PostMapping
    public ResponseEntity<SucursalDTO> create (@RequestBody SucursalDTO dto) {
        SucursalDTO created = sucursalService.crearSucursal(dto);
        return ResponseEntity.created(URI.create("/api/sucursales" + created.getId()))
                .body(created);
    }

    @PutMapping ("/{id}")
    public ResponseEntity<SucursalDTO> update (@PathVariable Long id, @RequestBody SucursalDTO dto) {
        return ResponseEntity.ok(sucursalService.actualizarSucursal(id, dto));
    }

    @DeleteMapping ("{/id}")
    public ResponseEntity<SucursalDTO> delete (@PathVariable Long id) {
        sucursalService.eliminarSucursal(id);
        return ResponseEntity.noContent().build();
    }
}
