package com.example.demo_rest.dominio.puertos.entrada;

import com.example.demo_rest.dominio.modelo.Saludo;

public interface ObtenerSaludoInputPort {
    Saludo ejecutar(String nombre);
}