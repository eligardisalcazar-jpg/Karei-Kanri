package com.kareikanri.movil;

/** Modelo de lavadora recibido desde la API. */
public class Lavadora {
    public Long id;
    public String codigo;
    public String modelo;
    public String estado;          // DISPONIBLE | EN_USO | MANTENIMIENTO
    public String estadoEtiqueta;  // texto para mostrar
}
