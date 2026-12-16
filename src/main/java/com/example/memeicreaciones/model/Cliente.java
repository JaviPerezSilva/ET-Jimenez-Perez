package com.example.memeicreaciones.model;

public class Cliente {
    private String rutCliente;
    private String nombre;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String rutCliente, String nombre, String telefono) {
        this.rutCliente = rutCliente;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) {
        this.rutCliente = rutCliente;
    }

    public String getNombreCliente() {
        return nombre;
    }

    public void setNombreCliente(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefonoCliente() {
        return telefono;
    }

    public void setTelefonoCliente(String telefono) {
        this.telefono = telefono;
    }
}
