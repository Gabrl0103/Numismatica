package com.numismatica.model;

import java.time.LocalDateTime;

public class Pieza {
    public enum Tipo        { MONEDA, BILLETE }
    public enum Estado      { EXCELENTE, BUENO, REGULAR, MALO }
    public enum Visibilidad { EXHIBICION, PRIVADO }

    private int id;
    private String nombre;
    private int anio;
    private String pais;
    private String serie;
    private Estado estado;
    private Tipo tipo;
    private Visibilidad visibilidad;
    private int propietarioId;
    private String descripcion;
    private double valorEstimado;
    private LocalDateTime fechaAgregado;
    private boolean activa;

    public Pieza(int id, String nombre, int anio, String pais, String serie,
                 Estado estado, Tipo tipo, Visibilidad visibilidad,
                 int propietarioId, String descripcion, double valorEstimado) {
        this.id = id;
        this.nombre = nombre;
        this.anio = anio;
        this.pais = pais;
        this.serie = serie;
        this.estado = estado;
        this.tipo = tipo;
        this.visibilidad = visibilidad;
        this.propietarioId = propietarioId;
        this.descripcion = descripcion;
        this.valorEstimado = valorEstimado;
        this.fechaAgregado = LocalDateTime.now();
        this.activa = true;
    }

    public int getId()                      { return id; }
    public String getNombre()               { return nombre; }
    public int getAnio()                    { return anio; }
    public String getPais()                 { return pais; }
    public String getSerie()                { return serie; }
    public Estado getEstado()               { return estado; }
    public Tipo getTipo()                   { return tipo; }
    public Visibilidad getVisibilidad()     { return visibilidad; }
    public int getPropietarioId()           { return propietarioId; }
    public String getDescripcion()          { return descripcion; }
    public double getValorEstimado()        { return valorEstimado; }
    public LocalDateTime getFechaAgregado() { return fechaAgregado; }
    public boolean isActiva()               { return activa; }

    public void setNombre(String v)         { this.nombre = v; }
    public void setAnio(int v)              { this.anio = v; }
    public void setPais(String v)           { this.pais = v; }
    public void setSerie(String v)          { this.serie = v; }
    public void setEstado(Estado v)         { this.estado = v; }
    public void setTipo(Tipo v)             { this.tipo = v; }
    public void setVisibilidad(Visibilidad v) { this.visibilidad = v; }
    public void setDescripcion(String v)    { this.descripcion = v; }
    public void setValorEstimado(double v)  { this.valorEstimado = v; }
    public void setActiva(boolean v)        { this.activa = v; }

    @Override
    public String toString() {
        return nombre + " (" + anio + ") - " + tipo + " - " + estado;
    }
}
