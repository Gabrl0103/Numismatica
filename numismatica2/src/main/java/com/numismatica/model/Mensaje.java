package com.numismatica.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Mensaje {
    private int id;
    private int remitenteId;
    private int destinatarioId;
    private int ofertaId; // context - which offer the chat is about
    private String texto;
    private LocalDateTime fecha;
    private boolean leido;

    // Denormalized
    private String nombreRemitente;

    public Mensaje(int id, int remitenteId, int destinatarioId, int ofertaId,
                   String texto, String nombreRemitente) {
        this.id = id;
        this.remitenteId = remitenteId;
        this.destinatarioId = destinatarioId;
        this.ofertaId = ofertaId;
        this.texto = texto;
        this.fecha = LocalDateTime.now();
        this.leido = false;
        this.nombreRemitente = nombreRemitente;
    }

    public int getId()               { return id; }
    public int getRemitenteId()      { return remitenteId; }
    public int getDestinatarioId()   { return destinatarioId; }
    public int getOfertaId()         { return ofertaId; }
    public String getTexto()         { return texto; }
    public LocalDateTime getFecha()  { return fecha; }
    public boolean isLeido()         { return leido; }
    public String getNombreRemitente() { return nombreRemitente; }

    public void setLeido(boolean v)  { this.leido = v; }

    public String getFechaFormateada() {
        return fecha.format(DateTimeFormatter.ofPattern("HH:mm dd/MM"));
    }
}
