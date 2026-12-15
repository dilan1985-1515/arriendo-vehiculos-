/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.arriendovehiculos.repository;

import com.mycompany.arriendovehiculos.dao.ArriendoDao;
import com.mycompany.arriendovehiculos.dao.ClienteDao;
import com.mycompany.arriendovehiculos.dao.VehiculoDao;
import com.mycompany.arriendovehiculos.exception.LicenciaVencida;
import com.mycompany.arriendovehiculos.exception.VehiculoNoDisponible;
import com.mycompany.arriendovehiculos.model.Arriendo;
import com.mycompany.arriendovehiculos.model.Cliente;
import com.mycompany.arriendovehiculos.model.Vehiculo;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Victor Ahumada V
 */
public class ArriendoRepository {

    private final VehiculoDao vehiculoDao;
    private final ClienteDao clienteDao;
    private final ArriendoDao arriendoDao;

    public ArriendoRepository(VehiculoDao vehiculoDao, ClienteDao clienteDao, ArriendoDao arriendoDao) {
        this.vehiculoDao = vehiculoDao;
        this.clienteDao = clienteDao;
        this.arriendoDao = arriendoDao;
    }

    public List<Vehiculo> listarVehiculos() {
        return vehiculoDao.listarTodos();
    }

    public List<Vehiculo> listarVehiculosDisponibles() {
        List<Vehiculo> disponibles = new ArrayList<>();
        for (Vehiculo v : vehiculoDao.listarTodos()) {
            if (v.isDisponible()) {
                disponibles.add(v);
            }
        }
        return disponibles;
    }

    public Vehiculo buscarVehiculoPorPatente(String patente) {
        return vehiculoDao.buscarPorPatente(patente);
    }

    public void registrarVehiculo(Vehiculo vehiculo) {
        vehiculoDao.insertar(vehiculo);
    }

    public void actualizarVehiculo(Vehiculo vehiculo) {
        vehiculoDao.actualizar(vehiculo);
    }

    public void eliminarVehiculo(String patente) {
        vehiculoDao.eliminar(patente);
    }

    public List<Cliente> listarClientes() {
        return clienteDao.listarTodos();
    }

    public Cliente buscarClientePorRut(String rut) {
        return clienteDao.buscarPorRut(rut);
    }

    public void registrarCliente(Cliente cliente) {
        clienteDao.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) {
        clienteDao.actualizar(cliente);
    }

    public void eliminarCliente(String rut) throws Exception {
        for (Arriendo a : arriendoDao.listarTodos()) {
            if (a.getCliente().getRut().equalsIgnoreCase(rut) && a.isActivo()) {
                throw new Exception("No se puede eliminar: el cliente tiene un arriendo activo.");
            }
        }
        arriendoDao.eliminarFinalizadosPorCliente(rut);
        clienteDao.eliminar(rut);
    }

    public List<Arriendo> listarArriendos() {
        return arriendoDao.listarTodos();
    }

    public void registrarArriendo(Cliente cliente, Vehiculo vehiculo, LocalDate fechaInicio, LocalDate fechaTermino)
            throws VehiculoNoDisponible, LicenciaVencida {

        if (cliente == null || vehiculo == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente y un vehículo.");
        }
        if (!vehiculo.isDisponible()) {
            throw new VehiculoNoDisponible("El vehículo " + vehiculo.getPatente() + " no está disponible.");
        }
        if (!cliente.isLicenciaVigente()) {
            throw new LicenciaVencida("El cliente " + cliente.getNombre() + " tiene la licencia vencida.");
        }
        if (fechaInicio == null || fechaTermino == null || !fechaTermino.isAfter(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de término debe ser posterior a la fecha de inicio.");
        }

        long dias = ChronoUnit.DAYS.between(fechaInicio, fechaTermino);
        double total = dias * vehiculo.getValorBaseDia();

        Arriendo arriendo = new Arriendo(cliente, vehiculo, fechaInicio, fechaTermino, total);
        arriendoDao.insertar(arriendo);
        vehiculoDao.actualizarDisponibilidad(vehiculo.getPatente(), false);
    }

    public void finalizarArriendo(Arriendo arriendo) {
        if (arriendo != null && arriendo.isActivo()) {
            arriendoDao.finalizarArriendo(arriendo.getIdArriendo());
            vehiculoDao.actualizarDisponibilidad(arriendo.getVehiculo().getPatente(), true);
        }
    }

    public void actualizarArriendo(Arriendo arriendo) {
        arriendoDao.actualizar(arriendo);
    }

}
