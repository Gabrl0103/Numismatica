package com.numismatica.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Oferta {
    public enum Estado { PENDIENTE, ACEPTADA, RECHAZADA }

    private int id;
    private int piezaId;
    private int compradorId;
    private int vendedorId;
    private double monto;
    private Estado estado;
    private String mensaje;
    private LocalDateTime fecha;

    // Denormalized for display
    private String nombrePieza;
    private String nombreComprador;
    private String nombreVendedor;

    public Oferta(int id, int piezaId, int compradorId, int vendedorId, double monto,
                  String mensaje, String nombrePieza, String nombreComprador, String nombreVendedor) {
        this.id = id;
        this.piezaId = piezaId;
        this.compradorId = compradorId;
        this.vendedorId = vendedorId;
        this.monto = monto;
        this.estado = Estado.PENDIENTE;
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
        this.nombrePieza = nombrePieza;
        this.nombreComprador = nombreComprador;
        this.nombreVendedor = nombreVendedor;
    }

    public int getId()                  { return id; }
    public int getPiezaId()             { return piezaId; }
    public int getCompradorId()         { return compradorId; }
    public int getVendedorId()          { return vendedorId; }
    public double getMonto()            { return monto; }
    public Estado getEstado()           { return estado; }
    public String getMensaje()          { return mensaje; }
    public LocalDateTime getFecha()     { return fecha; }
    public String getNombrePieza()      { return nombrePieza; }
    public String getNombreComprador()  { return nombreComprador; }
    public String getNombreVendedor()   { return nombreVendedor; }

    public void setEstado(Estado v)     { this.estado = v; }

    public String getFechaFormateada() {
        return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
