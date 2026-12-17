package com.example.memeicreaciones.model;

import java.time.LocalDate;

public class FunkoMascota extends FunkoPedido implements ConCaja{
    private static final int PRECIO_BASE = 35000;
    private static final int PRECIO_CAJA = 10000;

    private String tipoMascota;
    private String razaMascota;
    private boolean conCaja;

    public FunkoMascota(LocalDate fechaReserva, int cantFiguras, String codigo, String estado, Cliente cliente, String tipoMascota, String razaMascota, boolean conCaja) {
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
    public int calcularAjusteCaja() {
        return conCaja ? PRECIO_CAJA : 0;
    }
    @Override
    public int calcularPrecioFinal() {
        int precio = PRECIO_BASE;
        precio += calcularAjusteCaja();
        if ("Perro".equals(tipoMascota)) precio += 3000;
        return precio;
    }
}
