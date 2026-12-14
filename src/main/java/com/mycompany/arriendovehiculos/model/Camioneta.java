/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.model;

/**
 *
 * @author Victor Ahumada V
 */
public class Camioneta extends Vehiculo {
     private int capacidadCargaKg;
    private boolean traccion4x4;

    public Camioneta(String patente, String marca, String modelo, int anio, double valorBaseDia, boolean disponible,int capacidadCargaKg, boolean traccion4x4) {
        super(patente, marca, modelo, anio, valorBaseDia, disponible);
        this.capacidadCargaKg = capacidadCargaKg;
        this.traccion4x4 = traccion4x4;
    }

    @Override
    public double calcularTotal(int dias) {
        return (getValorBaseDia() * dias) + (capacidadCargaKg * 10.0);
    }

    @Override
    public String getTipo() {
        return "CAMIONETA";
    }

    public int getCapacidadCargaKg() {
        return capacidadCargaKg;
    }

    public void setCapacidadCargaKg(int capacidadCargaKg) {
        this.capacidadCargaKg = capacidadCargaKg;
    }

    public boolean isTraccion4x4() {
        return traccion4x4;
    }

    public void setTraccion4x4(boolean traccion4x4) {
        this.traccion4x4 = traccion4x4;
    }
}
