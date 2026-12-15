package com.example.memeicreaciones.model;

import java.time.LocalDate;

public class FunkoMascota extends FunkoPedido implements ConCaja{
    private static final int PRECIO_BASE = 35000;
    private static final int PRECIO_CAJA = 10000;

    private String tipoMascota;
    private String razaMascota;
    private boolean conCaja;

    public FunkoMascota(LocalDate fechaReserva, int cantFiguras, String codigo, boolean estado, Cliente cliente, String tipoMascota, String razaMascota, boolean conCaja) {
        super(fechaReserva, cantFiguras, codigo, estado, cliente);
        this.tipoMascota = tipoMascota;
        this.razaMascota = razaMascota;
        this.conCaja = conCaja;
    }

    public String getTipoMascota() {
        return tipoMascota;
    }

    public void setTipoMascota(String tipoMascota) {
        this.tipoMascota = tipoMascota;
    }

    public String getRazaMascota() {
        return razaMascota;
    }

    public void setRazaMascota(String razaMascota) {
        this.razaMascota = razaMascota;
    }

    public boolean isConCaja() {
        return conCaja;
    }

    public void setConCaja(boolean conCaja) {
        this.conCaja = conCaja;
    }
    @Override
    public boolean esConCaja(){
        return this.conCaja;
    }
    @Override
    public void registrarConCaja(){
        this.conCaja = true;
    }
    @Override
    public int calcularPrecioFinal() {
        int precio = PRECIO_BASE;
        if (conCaja) {
            precio += PRECIO_CAJA;
        }
        return precio;
    }
}
