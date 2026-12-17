package com.example.memeicreaciones.model;

import java.time.LocalDate;
import java.util.Date;

public class FunkoHumano extends FunkoPedido implements ConCaja{
    private static final int PRECIO_CAJA = 10000;
    private static final int RECARGO_ACCESORIO = 10000;

    private String genero;
    private int edad;
    private boolean conAccesorio;
    private boolean conCaja;

    public FunkoHumano(LocalDate fechaReserva, int cantFiguras, String codigo, String estado, Cliente cliente, String genero, int edad, boolean conCaja, boolean conAccesorio) {
        super(fechaReserva, cantFiguras, codigo, estado, cliente);
        this.genero = genero;
        this.edad = edad;
        this.conCaja = conCaja;
        this.conAccesorio = conAccesorio;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public boolean isConAccesorio() {
        return conAccesorio;
    }

    public void setConAccesorio(boolean conAccesorio) {
        this.conAccesorio = conAccesorio;
    }

    public boolean isConCaja() {
        return conCaja;
    }

    public void setConCaja(boolean conCaja) {
        this.conCaja = conCaja;
    }
    @Override
    public int calcularAjusteCaja() {
        return conCaja ? PRECIO_CAJA : 0;
    }

    @Override
    public int calcularPrecioFinal() {
        int precio = PRECIO_BASE;
        precio += calcularAjusteCaja();
        if (conAccesorio) precio += RECARGO_ACCESORIO;
        return precio;
    }
}
