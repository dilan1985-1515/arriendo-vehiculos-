/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.model;

/**
 *
 * @author Victor Ahumada V
 */
public class Arriendo {
    private int idArriendo;
    private Cliente cliente;
    private Vehiculo vehiculo;
    private java.time.LocalDate fechaInicio;
    private java.time.LocalDate fechaTermino;
    private double total;
    private boolean activo;

    public Arriendo(Cliente cliente, Vehiculo vehiculo, java.time.LocalDate fechaInicio,java.time.LocalDate fechaTermino, double total) {
        this.cliente = cliente;
        this.vehiculo = vehiculo;
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.total = total;
        this.activo = true;
    }

    public int getIdArriendo() {
        return idArriendo;
    }

    public void setIdArriendo(int idArriendo) {
        this.idArriendo = idArriendo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }

    public java.time.LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(java.time.LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public java.time.LocalDate getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(java.time.LocalDate fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
