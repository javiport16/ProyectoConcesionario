package com.example.demo.repositories;

import com.example.demo.models.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    // Listar vehículos disponibles de una marca
    List<Vehiculo> findByMarcaIdAndDisponibleTrue(Long marcaId);

    // Filtrar por tipo de combustible
    List<Vehiculo> findByCombustibleIgnoreCase(String combustible);

    // Filtrar por rango de potencia
    List<Vehiculo> findByCvBetween(Integer cvMin, Integer cvMax);

    // Filtrar por rango de precio
    List<Vehiculo> findByPrecioEurosBetween(Double precioMin, Double precioMax);

    // Filtrar por combustible dentro de una marca
    List<Vehiculo> findByMarcaIdAndCombustibleIgnoreCase(Long marcaId, String combustible);

    // Todos los de una marca
    List<Vehiculo> findByMarcaId(Long marcaId);
}
