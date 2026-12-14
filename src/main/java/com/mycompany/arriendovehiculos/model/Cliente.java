/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.model;

/**
 *
 * @author Victor Ahumada V
 */
public class Cliente {
     private String rut;
    private String nombre;
    private String telefono;
    private boolean licenciaVigente;

    public Cliente(String rut, String nombre, String telefono, boolean licenciaVigente) {
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
        this.licenciaVigente = licenciaVigente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isLicenciaVigente() {
        return licenciaVigente;
    }

    public void setLicenciaVigente(boolean licenciaVigente) {
        this.licenciaVigente = licenciaVigente;
    }
}
