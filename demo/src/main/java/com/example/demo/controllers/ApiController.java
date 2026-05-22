package com.example.demo.controllers;

import com.example.demo.models.Marca;
import com.example.demo.models.Vehiculo;
import com.example.demo.services.ConcesionarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST del concesionario.
 * Base URL: /api/marcas y /api/vehiculos
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private ConcesionarioService service;

    // ─── MARCAS ────────────────────────────────────────────────────────────────

    /** GET /api/marcas?nombre=ford&pais=USA */
    @GetMapping("/marcas")
    public List<Marca> listarMarcas(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String pais) {
        return service.listarMarcas(nombre, pais);
    }

    /** GET /api/marcas/{id} */
    @GetMapping("/marcas/{id}")
    public ResponseEntity<Marca> obtenerMarca(@PathVariable Long id) {
        return service.obtenerMarca(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/marcas */
    @PostMapping("/marcas")
    public Marca crearMarca(@RequestBody Marca marca) {
        return service.guardarMarca(marca);
    }

    /** PUT /api/marcas/{id} */
    @PutMapping("/marcas/{id}")
    public ResponseEntity<Marca> actualizarMarca(@PathVariable Long id, @RequestBody Marca datos) {
        return service.obtenerMarca(id).map(m -> {
            m.setNombre(datos.getNombre());
            m.setPais(datos.getPais());
            m.setFundacion(datos.getFundacion());
            return ResponseEntity.ok(service.guardarMarca(m));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** DELETE /api/marcas/{id} */
    @DeleteMapping("/marcas/{id}")
    public ResponseEntity<Void> borrarMarca(@PathVariable Long id) {
        if (service.obtenerMarca(id).isEmpty()) return ResponseEntity.notFound().build();
        service.borrarMarca(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/marcas/{id}/vehiculos — vehículos disponibles de una marca */
    @GetMapping("/marcas/{id}/vehiculos")
    public ResponseEntity<List<Vehiculo>> vehiculosDisponibles(@PathVariable Long id) {
        if (service.obtenerMarca(id).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(service.vehiculosDisponiblesDeMarca(id));
    }

    // ─── VEHÍCULOS ─────────────────────────────────────────────────────────────

    /**
     * GET /api/vehiculos
     * Filtros opcionales: ?combustible=electrico
     *                     ?precioMin=10000&precioMax=30000
     *                     ?cvMin=100&cvMax=300
     */
    @GetMapping("/vehiculos")
    public List<Vehiculo> listarVehiculos(
            @RequestParam(required = false) String combustible,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) Integer cvMin,
            @RequestParam(required = false) Integer cvMax) {
        return service.listarVehiculos(combustible, precioMin, precioMax, cvMin, cvMax);
    }

    /** GET /api/vehiculos/{id} */
    @GetMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> obtenerVehiculo(@PathVariable Long id) {
        return service.obtenerVehiculo(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/vehiculos */
    @PostMapping("/vehiculos")
    public ResponseEntity<Vehiculo> crearVehiculo(@RequestBody Vehiculo vehiculo) {
        // El JSON debe incluir "marca": {"id": X}
        if (vehiculo.getMarca() == null || vehiculo.getMarca().getId() == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.guardarVehiculo(vehiculo));
    }

    /** PUT /api/vehiculos/{id} */
    @PutMapping("/vehiculos/{id}")
    public ResponseEntity<Vehiculo> actualizarVehiculo(@PathVariable Long id, @RequestBody Vehiculo datos) {
        return service.obtenerVehiculo(id).map(v -> {
            v.setModelo(datos.getModelo());
            v.setAnio(datos.getAnio());
            v.setCombustible(datos.getCombustible());
            v.setCv(datos.getCv());
            v.setPrecioEuros(datos.getPrecioEuros());
            v.setDisponible(datos.getDisponible());
            if (datos.getMarca() != null) v.setMarca(datos.getMarca());
            return ResponseEntity.ok(service.guardarVehiculo(v));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** DELETE /api/vehiculos/{id} */
    @DeleteMapping("/vehiculos/{id}")
    public ResponseEntity<Void> borrarVehiculo(@PathVariable Long id) {
        if (service.obtenerVehiculo(id).isEmpty()) return ResponseEntity.notFound().build();
        service.borrarVehiculo(id);
        return ResponseEntity.noContent().build();
    }

    /** PATCH /api/vehiculos/{id}/vender — marcar como vendido */
    @PatchMapping("/vehiculos/{id}/vender")
    public ResponseEntity<Vehiculo> marcarVendido(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.marcarComoVendido(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
