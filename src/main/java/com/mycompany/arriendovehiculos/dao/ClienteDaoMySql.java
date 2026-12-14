/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.dao;
import com.mycompany.arriendovehiculos.database.ConexionBaseDeDatos;
import com.mycompany.arriendovehiculos.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Victor Ahumada V
 */

public class ClienteDaoMySql implements ClienteDao {

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono, licencia_vigente FROM cliente";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getBoolean("licencia_vigente")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clientes;
    }

    @Override
    public Cliente buscarPorRut(String rut) {
        String sql = "SELECT rut, nombre, telefono, licencia_vigente FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getBoolean("licencia_vigente")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO cliente (rut, nombre, telefono, licencia_vigente) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setBoolean(4, cliente.isLicenciaVigente());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, telefono = ?, licencia_vigente = ? WHERE rut = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setBoolean(3, cliente.isLicenciaVigente());
            ps.setString(4, cliente.getRut());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(String rut) {
        String sql = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
