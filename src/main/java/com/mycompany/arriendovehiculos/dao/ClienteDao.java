/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.arriendovehiculos.dao;
import com.mycompany.arriendovehiculos.model.Cliente;
import java.util.List;
/**
 *
 * @author Victor Ahumada V
 */

public interface ClienteDao {
    List<Cliente> listarTodos();
    Cliente buscarPorRut(String rut);
    void insertar(Cliente cliente);
    void actualizar(Cliente cliente);
    void eliminar(String rut);
}