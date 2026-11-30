package com.kareikanri.movil;

/** Cuerpo JSON para crear una reserva. */
public class ReservaRequest {
    public Long lavadoraId;
    public String nombreCliente;
    public String fechaInicio;  // yyyy-MM-dd
    public String fechaFin;

    public ReservaRequest(Long lavadoraId, String nombreCliente, String fechaInicio, String fechaFin) {
        this.lavadoraId = lavadoraId;
        this.nombreCliente = nombreCliente;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }
}
