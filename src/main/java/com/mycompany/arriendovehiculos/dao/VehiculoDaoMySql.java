/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.dao;
import com.mycompany.arriendovehiculos.database.ConexionBaseDeDatos;
import com.mycompany.arriendovehiculos.model.Auto;
import com.mycompany.arriendovehiculos.model.Camioneta;
import com.mycompany.arriendovehiculos.model.Motocicleta;
import com.mycompany.arriendovehiculos.model.Vehiculo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Victor Ahumada V
 */

public class VehiculoDaoMySql implements VehiculoDao {

    @Override
    public List<Vehiculo> listarTodos() {
        List<Vehiculo> vehiculos = new ArrayList<>();
        String sql = "SELECT * FROM vehiculo";

        try (Connection con = ConexionBaseDeDatos.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                vehiculos.add(mapearVehiculo(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return vehiculos;
    }

    @Override
    public Vehiculo buscarPorPatente(String patente) {
        String sql = "SELECT * FROM vehiculo WHERE patente = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearVehiculo(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void insertar(Vehiculo vehiculo) {
        String sql = "INSERT INTO vehiculo (patente, tipo, marca, modelo, anio, valor_base_dia, disponible, "
                   + "cantidad_puertas, tipo_transmision, capacidad_carga_kg, traccion_4x4, cilindrada) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBaseDeDatos.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vehiculo.getPatente());
            ps.setString(2, vehiculo.getTipo());
            ps.setString(3, vehiculo.getMarca());
            ps.setString(4, vehiculo.getModelo());
            ps.setInt(5, vehiculo.getAnio());
            ps.setDouble(6, vehiculo.getValorBaseDia());
            ps.setBoolean(7, vehiculo.isDisponible());

            if (vehiculo instanceof Auto) {
                Auto auto = (Auto) vehiculo;
                ps.setInt(8, auto.getCantidadPuertas());
                ps.setString(9, auto.getTipoTransmision());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
                ps.setNull(12, Types.INTEGER);
            } else if (vehiculo instanceof Camioneta) {
                Camioneta cam = (Camioneta) vehiculo;
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, cam.getCapacidadCargaKg());
                ps.setBoolean(11, cam.isTraccion4x4());
                ps.setNull(12, Types.INTEGER);
            } else if (vehiculo instanceof Motocicleta) {
                Motocicleta moto = (Motocicleta) vehiculo;
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
                ps.setInt(12, moto.getCilindrada());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) {
        String sql = "UPDATE vehiculo SET marca = ?, modelo = ?, anio = ?, valor_base_dia = ?, disponible = ? "
                   + "WHERE patente = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vehiculo.getMarca());
            ps.setString(2, vehiculo.getModelo());
            ps.setInt(3, vehiculo.getAnio());
            ps.setDouble(4, vehiculo.getValorBaseDia());
            ps.setBoolean(5, vehiculo.isDisponible());
            ps.setString(6, vehiculo.getPatente());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actualizarDisponibilidad(String patente, boolean disponible) {
        String sql = "UPDATE vehiculo SET disponible = ? WHERE patente = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, disponible);
            ps.setString(2, patente);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(String patente) {
        String sql = "DELETE FROM vehiculo WHERE patente = ?";

        try (Connection con = ConexionBaseDeDatos.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patente);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        String patente = rs.getString("patente");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        double valorBaseDia = rs.getDouble("valor_base_dia");
        boolean disponible = rs.getBoolean("disponible");

        if ("AUTO".equalsIgnoreCase(tipo)) {
            int puertas = rs.getInt("cantidad_puertas");
            String transmision = rs.getString("tipo_transmision");
            return new Auto(patente, marca, modelo, anio, valorBaseDia, disponible, puertas, transmision);
        } else if ("CAMIONETA".equalsIgnoreCase(tipo)) {
            int carga = rs.getInt("capacidad_carga_kg");
            boolean traccion = rs.getBoolean("traccion_4x4");
            return new Camioneta(patente, marca, modelo, anio, valorBaseDia, disponible, carga, traccion);
        } else {
            int cilindrada = rs.getInt("cilindrada");
            return new Motocicleta(patente, marca, modelo, anio, valorBaseDia, disponible, cilindrada);
        }
    }
}