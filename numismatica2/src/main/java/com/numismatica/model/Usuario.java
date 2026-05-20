package com.numismatica.model;

import java.time.LocalDateTime;

public class Usuario {
    private int id;
    private String nombre;
    private String email;
    private String password;
    private boolean esAdmin;
    private LocalDateTime fechaRegistro;
    private boolean activo;

    public Usuario(int id, String nombre, String email, String password, boolean esAdmin) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.esAdmin = esAdmin;
        this.fechaRegistro = LocalDateTime.now();
        this.activo = true;
    }

    public int getId()                    { return id; }
    public String getNombre()             { return nombre; }
    public String getEmail()              { return email; }
    public String getPassword()           { return password; }
    public boolean isAdmin()              { return esAdmin; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public boolean isActivo()             { return activo; }

    public void setNombre(String v)       { this.nombre = v; }
    public void setEmail(String v)        { this.email = v; }
    public void setPassword(String v)     { this.password = v; }
    public void setActivo(boolean v)      { this.activo = v; }

    @Override public String toString()    { return nombre + " <" + email + ">"; }
}
