package com.example.demo.repositories;

import com.example.demo.models.Marca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarcaRepository extends JpaRepository<Marca, Long> {

    // Filtrar marcas por nombre (búsqueda parcial)
    List<Marca> findByNombreContainingIgnoreCase(String nombre);

    // Filtrar marcas por país
    List<Marca> findByPaisIgnoreCase(String pais);
}
