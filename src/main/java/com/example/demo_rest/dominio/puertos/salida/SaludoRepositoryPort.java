package com.example.demo_rest.dominio.puertos.salida;

import com.example.demo_rest.dominio.modelo.Saludo;

import java.util.List;

/**
 * Puerto de salida: contrato que el dominio exige para persistir saludos.
 * La implementación concreta (JPA, etc.) vive en infraestructura/adaptadores/salida.
 */
public interface SaludoRepositoryPort {
    void guardar(Saludo saludo);
    List<Saludo> listarTodos();
}
