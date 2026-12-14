/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.arriendovehiculos.dao;
import com.mycompany.arriendovehiculos.model.Vehiculo;
import java.util.List;
/**
 *
 * @author Victor Ahumada V
 */

public interface VehiculoDao {
    List<Vehiculo> listarTodos();
    Vehiculo buscarPorPatente(String patente);
    void insertar(Vehiculo vehiculo);
    void actualizar(Vehiculo vehiculo);
    void actualizarDisponibilidad(String patente, boolean disponible);
    void eliminar(String patente);
}