package com.example.demo_rest.infraestructura.adaptadores.entrada;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo_rest.dominio.modelo.Saludo;
import com.example.demo_rest.dominio.puertos.entrada.ObtenerSaludoInputPort;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Tag(name = "Saludos", description = "API de saludos — demo de arquitectura hexagonal")
@RestController
@RequestMapping("/api/saludos")
@Validated
public class SaludoRestAdapter {

    private final ObtenerSaludoInputPort puerto;

    public SaludoRestAdapter(ObtenerSaludoInputPort puerto) {
        this.puerto = puerto;
    }

    @Operation(summary = "Obtener saludo personalizado")
    @GetMapping
    public ResponseEntity<Saludo> obtenerSaludo(
            @Parameter(description = "Nombre del usuario a saludar")
            @RequestParam(defaultValue = "DebianUser")
            @NotBlank(message = "El nombre no puede estar vacío")
            @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
            String nombre) {
        return ResponseEntity.ok(puerto.ejecutar(nombre));
    }
}
