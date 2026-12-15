/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.dao;

import com.mycompany.arriendovehiculos.database.ConexionBaseDeDatos;
import com.mycompany.arriendovehiculos.model.Arriendo;
import com.mycompany.arriendovehiculos.model.Cliente;
import com.mycompany.arriendovehiculos.model.Vehiculo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Victor Ahumada V
 */
public class ArriendoDaoSql implements ArriendoDao {

    private final ClienteDao clienteDao = new ClienteDaoMySql();
    private final VehiculoDao vehiculoDao = new VehiculoDaoMySql();

    @Override
    public List<Arriendo> listarTodos() {
        List<Arriendo> arriendos = new ArrayList<>();
        String sql = "SELECT id_arriendo, rut_cliente, patente_vehiculo, fecha_inicio, fecha_termino, total, activo "
                + "FROM arriendo";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = clienteDao.buscarPorRut(rs.getString("rut_cliente"));
                Vehiculo vehiculo = vehiculoDao.buscarPorPatente(rs.getString("patente_vehiculo"));

                Arriendo arriendo = new Arriendo(
                        cliente,
                        vehiculo,
                        rs.getDate("fecha_inicio").toLocalDate(),
                        rs.getDate("fecha_termino").toLocalDate(),
                        rs.getDouble("total")
                );
                arriendo.setIdArriendo(rs.getInt("id_arriendo"));
                arriendo.setActivo(rs.getBoolean("activo"));

                arriendos.add(arriendo);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return arriendos;
    }

    @Override
    public void insertar(Arriendo arriendo) {
        String sql = "INSERT INTO arriendo (rut_cliente, patente_vehiculo, fecha_inicio, fecha_termino, total, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, arriendo.getCliente().getRut());
            ps.setString(2, arriendo.getVehiculo().getPatente());
            ps.setDate(3, Date.valueOf(arriendo.getFechaInicio()));
            ps.setDate(4, Date.valueOf(arriendo.getFechaTermino()));
            ps.setDouble(5, arriendo.getTotal());
            ps.setBoolean(6, arriendo.isActivo());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void finalizarArriendo(int idArriendo) {
        String sql = "UPDATE arriendo SET activo = false WHERE id_arriendo = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idArriendo);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminarFinalizadosPorCliente(String rut) throws SQLException {
        String sql = "DELETE FROM arriendo WHERE rut_cliente = ? AND activo = 0";
        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Arriendo arriendo) {
        String sql = "UPDATE arriendo SET fecha_inicio = ?, fecha_termino = ?, total = ?, activo = ? WHERE id_arriendo = ?";
        try (Connection con = ConexionBaseDeDatos.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(arriendo.getFechaInicio()));
            ps.setDate(2, java.sql.Date.valueOf(arriendo.getFechaTermino()));
            ps.setDouble(3, arriendo.getTotal());
            ps.setBoolean(4, arriendo.isActivo());
            ps.setInt(5, arriendo.getIdArriendo());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
