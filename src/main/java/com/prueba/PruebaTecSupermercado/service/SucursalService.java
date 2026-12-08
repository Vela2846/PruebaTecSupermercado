package com.prueba.PruebaTecSupermercado.service;

import com.prueba.PruebaTecSupermercado.dto.SucursalDTO;
import com.prueba.PruebaTecSupermercado.mapper.Mapper;
import com.prueba.PruebaTecSupermercado.model.Sucursal;
import com.prueba.PruebaTecSupermercado.repository.SucursalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SucursalService implements ISucursalService {

    @Autowired
    private SucursalRepository repo;

    //Traer suscursal
    @Override
    public List<SucursalDTO> TraerSucursal() {
        return repo.findAll()
                .stream()
                .map(Mapper::toDTO)
                .toList();
    }

    //Crear Sucursal
    @Override
    public SucursalDTO crearSucursal(SucursalDTO sucursalDTO) {
        Sucursal suc = Sucursal.builder()
                .nombre(sucursalDTO.getNombre())
                .direccion(sucursalDTO.getDireccion())
                .build();
        return Mapper.toDTO(repo.save(suc));
    }

    //Actualizar Sucursal
    @Override
    public SucursalDTO actualizarSucursal(Long id, SucursalDTO sucursalDTO) {
        Sucursal suc = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Sucursal no encontrado"));

        suc.setNombre(sucursalDTO.getNombre());
        suc.setDireccion(sucursalDTO.getDireccion());
        return Mapper.toDTO(repo.save(suc));
    }

    //Eliminar sucursal
    @Override
    public void eliminarSucursal(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Sucursal no encontrado");
        }
        repo.deleteById(id);

    }
}
