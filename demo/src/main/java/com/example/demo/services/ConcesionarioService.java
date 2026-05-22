package com.example.demo.services;

import com.example.demo.models.Marca;
import com.example.demo.models.Vehiculo;
import com.example.demo.repositories.MarcaRepository;
import com.example.demo.repositories.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ConcesionarioService {

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    // ─── MARCAS ────────────────────────────────────────────────────────────────

    public List<Marca> listarMarcas() {
        return marcaRepository.findAll();
    }

    public List<Marca> listarMarcas(String nombre, String pais) {
        if (nombre != null && !nombre.isBlank()) {
            return marcaRepository.findByNombreContainingIgnoreCase(nombre);
        }
        if (pais != null && !pais.isBlank()) {
            return marcaRepository.findByPaisIgnoreCase(pais);
        }
        return marcaRepository.findAll();
    }

    public Optional<Marca> obtenerMarca(Long id) {
        return marcaRepository.findById(id);
    }

    public Marca guardarMarca(Marca marca) {
        return marcaRepository.save(marca);
    }

    public void borrarMarca(Long id) {
        marcaRepository.deleteById(id); // cascade borra también sus vehículos
    }

    // ─── VEHÍCULOS ─────────────────────────────────────────────────────────────

    public List<Vehiculo> listarVehiculos() {
        return vehiculoRepository.findAll();
    }

    /**
     * Listado con filtros opcionales.
     * Orden de prioridad: combustible > rango de precio > rango de CV > todos
     */
    public List<Vehiculo> listarVehiculos(String combustible, Double precioMin, Double precioMax,
                                          Integer cvMin, Integer cvMax) {
        if (combustible != null && !combustible.isBlank()) {
            return vehiculoRepository.findByCombustibleIgnoreCase(combustible);
        }
        if (precioMin != null && precioMax != null) {
            return vehiculoRepository.findByPrecioEurosBetween(precioMin, precioMax);
        }
        if (cvMin != null && cvMax != null) {
            return vehiculoRepository.findByCvBetween(cvMin, cvMax);
        }
        return vehiculoRepository.findAll();
    }

    public Optional<Vehiculo> obtenerVehiculo(Long id) {
        return vehiculoRepository.findById(id);
    }

    public Vehiculo guardarVehiculo(Vehiculo vehiculo) {
        return vehiculoRepository.save(vehiculo);
    }

    public void borrarVehiculo(Long id) {
        vehiculoRepository.deleteById(id);
    }

    /**
     * Marcar un vehículo como vendido (disponible = false)
     */
    public Vehiculo marcarComoVendido(Long id) {
        Vehiculo v = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado: " + id));
        v.setDisponible(false);
        return vehiculoRepository.save(v);
    }

    /**
     * Listar vehículos disponibles de una marca concreta
     */
    public List<Vehiculo> vehiculosDisponiblesDeMarca(Long marcaId) {
        return vehiculoRepository.findByMarcaIdAndDisponibleTrue(marcaId);
    }
}
