package com.example.demo.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vehiculos")
@Data
@NoArgsConstructor
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelo;

    private Integer anio; // año del vehículo

    private String combustible; // gasolina, diesel, eléctrico, híbrido

    private Integer cv; // caballos de vapor (potencia)

    private Double precioEuros;

    private Boolean disponible = true; // true = disponible, false = vendido

    @ManyToOne
    @JoinColumn(name = "marca_id", nullable = false)
    private Marca marca;
}
