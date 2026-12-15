/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.arriendovehiculos.dao;
import com.mycompany.arriendovehiculos.model.Arriendo;
import java.util.List;
import java.sql.SQLException;
/**
 *
 * @author Victor Ahumada V
 */
public interface ArriendoDao {
    List<Arriendo> listarTodos();
    void insertar(Arriendo arriendo);
    void actualizar(Arriendo arriendo);
    void finalizarArriendo(int idArriendo);
    void eliminarFinalizadosPorCliente(String rut) throws SQLException;
}
