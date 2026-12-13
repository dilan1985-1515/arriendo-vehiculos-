/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.model;

/**
 *
 * @author Victor Ahumada V
 */
public abstract class Vehiculo implements Cobrable  {
   private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private double valorBaseDia;
    private boolean disponible;

    public Vehiculo(String patente, String marca, String modelo, int anio, double valorBaseDia, boolean disponible) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.valorBaseDia = valorBaseDia;
        this.disponible = disponible;
    }

    public double calcularTotal(int dias, double descuento) {
        double total = calcularTotal(dias) - descuento;
        if (total < 0) {
            return 0;
        }
        return total;
    }

    public abstract String getTipo();

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public double getValorBaseDia() {
        return valorBaseDia;
    }

    public void setValorBaseDia(double valorBaseDia) {
        this.valorBaseDia = valorBaseDia;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
