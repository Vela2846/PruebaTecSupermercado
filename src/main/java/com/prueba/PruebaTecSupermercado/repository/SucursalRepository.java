package com.prueba.PruebaTecSupermercado.repository;

import com.prueba.PruebaTecSupermercado.model.Sucursal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SucursalRepository extends JpaRepository<Sucursal,Long> { // Importa de Sucursal, siendo Long el dato principal

}
