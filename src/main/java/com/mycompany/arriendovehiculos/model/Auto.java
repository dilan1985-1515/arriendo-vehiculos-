/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.model;

/**
 *
 * @author Victor Ahumada V
 */
public class Auto extends Vehiculo {
     private int cantidadPuertas;
    private String tipoTransmision;

    public Auto(String patente, String marca, String modelo, int anio, double valorBaseDia, boolean disponible,
                int cantidadPuertas, String tipoTransmision) {
        super(patente, marca, modelo, anio, valorBaseDia, disponible);
        this.cantidadPuertas = cantidadPuertas;
        this.tipoTransmision = tipoTransmision;
    }

    @Override
    public double calcularTotal(int dias) {
        return getValorBaseDia() * dias;
    }

    @Override
    public String getTipo() {
        return "AUTO";
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public void setCantidadPuertas(int cantidadPuertas) {
        this.cantidadPuertas = cantidadPuertas;
    }

    public String getTipoTransmision() {
        return tipoTransmision;
    }

    public void setTipoTransmision(String tipoTransmision) {
        this.tipoTransmision = tipoTransmision;
    }
}
