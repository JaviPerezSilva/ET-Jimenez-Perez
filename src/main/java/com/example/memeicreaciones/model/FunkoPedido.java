package com.example.memeicreaciones.model;

import java.time.LocalDate;
import java.util.Date;

public abstract class FunkoPedido {
    protected static final int PRECIO_BASE = 35000;
    private LocalDate fechaReserva;
    private int cantFiguras;
    private String codigo;
    private String estado;
    private Cliente cliente;

    public FunkoPedido() {
    }

    public FunkoPedido(LocalDate fechaReserva, int cantFiguras, String codigo, String estado,  Cliente cliente) {
        this.fechaReserva = fechaReserva;
        this.cantFiguras = cantFiguras;
        this.codigo = codigo;
        this.estado = estado;
        this.cliente = cliente;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDate fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public int getCantFiguras() {
        return cantFiguras;
    }

    public void setCantFiguras(int cantFiguras) {
        this.cantFiguras = cantFiguras;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String isEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public String toString() {return "Codigo: " + this.codigo;}
    public int getPrecioFinal() {
        return calcularPrecioFinal();
    }
    abstract public int calcularPrecioFinal();
}
