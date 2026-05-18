package com.example.demo_rest.aplicacion;

import org.springframework.stereotype.Service;

import com.example.demo_rest.dominio.modelo.Saludo;
import com.example.demo_rest.dominio.puertos.entrada.ObtenerSaludoInputPort;

@Service // Esta es la única concesión a Spring para que lo gestione
public class SaludoService implements ObtenerSaludoInputPort {
    @Override
    public Saludo ejecutar(String nombre) {
        String texto = "Hola " + nombre + ", desde la Arquitectura Hexagonal";
        return new Saludo(texto, nombre);
    }
}