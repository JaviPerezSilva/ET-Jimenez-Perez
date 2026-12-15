package com.example.memeicreaciones.model;

import java.time.LocalDate;
import java.util.Date;

public abstract class FunkoPedido {
    private LocalDate fechaReserva;
    private int cantFiguras;
    private String codigo;
    private boolean estado;

    public FunkoPedido() {
    }

    public FunkoPedido(LocalDate fechaReserva, int cantFiguras, String codigo, boolean estado) {
        this.fechaReserva = fechaReserva;
        this.cantFiguras = cantFiguras;
        this.codigo = codigo;
        this.estado = estado;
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

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }
    @Override
    public String toString() {return "Codigo: " + this.codigo;}
    public int getPrecioFinal() {
        return calcularPrecioFinal();
    }
    abstract public int calcularPrecioFinal();
}
