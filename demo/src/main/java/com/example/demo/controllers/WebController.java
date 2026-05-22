package com.example.demo.controllers;

import com.example.demo.models.Marca;
import com.example.demo.models.Vehiculo;
import com.example.demo.repositories.MarcaRepository;
import com.example.demo.services.ConcesionarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador web con vistas Thymeleaf.
 * Base URL: /web/marcas y /web/vehiculos
 */
@Controller
@RequestMapping("/web")
public class WebController {

    @Autowired
    private ConcesionarioService service;

    @Autowired
    private MarcaRepository marcaRepository;

    // ─── MARCAS ────────────────────────────────────────────────────────────────

    /** GET /web/marcas — listado con filtro opcional */
    @GetMapping("/marcas")
    public String listarMarcas(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String pais,
            Model model) {
        model.addAttribute("marcas", service.listarMarcas(nombre, pais));
        model.addAttribute("nombre", nombre);
        model.addAttribute("pais", pais);
        return "marcas/lista";
    }

    /** GET /web/marcas/{id} — detalle de marca con sus vehículos */
    @GetMapping("/marcas/{id}")
    public String detalleMarca(@PathVariable Long id, Model model) {
        Marca marca = service.obtenerMarca(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        model.addAttribute("marca", marca);
        model.addAttribute("vehiculosDisponibles", service.vehiculosDisponiblesDeMarca(id));
        return "marcas/detalle";
    }

    /** GET /web/marcas/nueva — formulario de creación */
    @GetMapping("/marcas/nueva")
    public String formNuevaMarca(Model model) {
        model.addAttribute("marca", new Marca());
        return "marcas/nueva";
    }

    /** POST /web/marcas/nueva — guardar nueva marca */
    @PostMapping("/marcas/nueva")
    public String guardarMarca(@ModelAttribute Marca marca) {
        service.guardarMarca(marca);
        return "redirect:/web/marcas";
    }

    /** GET /web/marcas/editar/{id} — formulario de edición */
    @GetMapping("/marcas/editar/{id}")
    public String formEditarMarca(@PathVariable Long id, Model model) {
        Marca marca = service.obtenerMarca(id)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        model.addAttribute("marca", marca);
        return "marcas/editar";
    }

    /** POST /web/marcas/editar/{id} — guardar cambios */
    @PostMapping("/marcas/editar/{id}")
    public String actualizarMarca(@PathVariable Long id, @ModelAttribute Marca datos) {
        service.obtenerMarca(id).ifPresent(m -> {
            m.setNombre(datos.getNombre());
            m.setPais(datos.getPais());
            m.setFundacion(datos.getFundacion());
            service.guardarMarca(m);
        });
        return "redirect:/web/marcas";
    }

    /** POST /web/marcas/borrar/{id} — borrar marca (y sus vehículos en cascada) */
    @PostMapping("/marcas/borrar/{id}")
    public String borrarMarca(@PathVariable Long id) {
        service.borrarMarca(id);
        return "redirect:/web/marcas";
    }

    // ─── VEHÍCULOS ─────────────────────────────────────────────────────────────

    /** GET /web/vehiculos — listado con filtros opcionales */
    @GetMapping("/vehiculos")
    public String listarVehiculos(
            @RequestParam(required = false) String combustible,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) Integer cvMin,
            @RequestParam(required = false) Integer cvMax,
            Model model) {
        model.addAttribute("vehiculos", service.listarVehiculos(combustible, precioMin, precioMax, cvMin, cvMax));
        model.addAttribute("combustible", combustible);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("cvMin", cvMin);
        model.addAttribute("cvMax", cvMax);
        return "vehiculos/lista";
    }

    /** GET /web/vehiculos/nueva — formulario de creación */
    @GetMapping("/vehiculos/nueva")
    public String formNuevoVehiculo(Model model) {
        model.addAttribute("vehiculo", new Vehiculo());
        model.addAttribute("marcas", marcaRepository.findAll());
        return "vehiculos/nueva";
    }

    /** POST /web/vehiculos/nueva — guardar nuevo vehículo */
    @PostMapping("/vehiculos/nueva")
    public String guardarVehiculo(@ModelAttribute Vehiculo vehiculo,
                                  @RequestParam Long marcaId) {
        Marca marca = service.obtenerMarca(marcaId)
                .orElseThrow(() -> new RuntimeException("Marca no encontrada"));
        vehiculo.setMarca(marca);
        if (vehiculo.getDisponible() == null) vehiculo.setDisponible(true);
        service.guardarVehiculo(vehiculo);
        return "redirect:/web/vehiculos";
    }

    /** GET /web/vehiculos/editar/{id} — formulario de edición */
    @GetMapping("/vehiculos/editar/{id}")
    public String formEditarVehiculo(@PathVariable Long id, Model model) {
        Vehiculo vehiculo = service.obtenerVehiculo(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));
        model.addAttribute("vehiculo", vehiculo);
        model.addAttribute("marcas", marcaRepository.findAll());
        return "vehiculos/editar";
    }

    /** POST /web/vehiculos/editar/{id} — guardar cambios */
    @PostMapping("/vehiculos/editar/{id}")
    public String actualizarVehiculo(@PathVariable Long id,
                                     @ModelAttribute Vehiculo datos,
                                     @RequestParam Long marcaId) {
        service.obtenerVehiculo(id).ifPresent(v -> {
            v.setModelo(datos.getModelo());
            v.setAnio(datos.getAnio());
            v.setCombustible(datos.getCombustible());
            v.setCv(datos.getCv());
            v.setPrecioEuros(datos.getPrecioEuros());
            v.setDisponible(datos.getDisponible() != null && datos.getDisponible());
            service.obtenerMarca(marcaId).ifPresent(v::setMarca);
            service.guardarVehiculo(v);
        });
        return "redirect:/web/vehiculos";
    }

    /** POST /web/vehiculos/borrar/{id} */
    @PostMapping("/vehiculos/borrar/{id}")
    public String borrarVehiculo(@PathVariable Long id) {
        service.borrarVehiculo(id);
        return "redirect:/web/vehiculos";
    }

    /** POST /web/vehiculos/vender/{id} — marcar como vendido */
    @PostMapping("/vehiculos/vender/{id}")
    public String marcarVendido(@PathVariable Long id) {
        service.marcarComoVendido(id);
        return "redirect:/web/vehiculos";
    }
}
