package com.example.memeicreaciones.model;

public class Cliente {
    private String rutCliente;
    private String nombreCliente;
    private String telefonoCliente;

    public Cliente() {
    }

    public Cliente(String rutCliente, String nombreCliente, String telefonoCliente) {
        this.rutCliente = rutCliente;
        this.nombreCliente = nombreCliente;
        this.telefonoCliente = telefonoCliente;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) {
        this.rutCliente = rutCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }
}
