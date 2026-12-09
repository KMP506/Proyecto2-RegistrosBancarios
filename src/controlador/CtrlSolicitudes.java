/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
import java.math.BigDecimal;
import java.util.ArrayList;
import javax.swing.JOptionPane;

import modelo.Solicitud;
import modelo.enums.TipoOperacion;
import modelo.enums.EstadoSolicitud;
import modelo.servicio.OperacionBancariaServicio;
import modelo.hilos.ProcesadorSolicitudes;
import vista.PnlSolicitudes;
/**
 *
 * @author kevin
 */
public class CtrlSolicitudes {
    
    private ArrayList<Solicitud> solicitudes;
    private int consecutivo;
    private OperacionBancariaServicio servicio;
    private ProcesadorSolicitudes procesador;
    private PnlSolicitudes vista;

    public CtrlSolicitudes() {
        this.solicitudes = new ArrayList<>();
        this.consecutivo = 1;
        this.servicio = new OperacionBancariaServicio();
        this.procesador = new ProcesadorSolicitudes();
        this.vista = null;
    }

    public CtrlSolicitudes(PnlSolicitudes vista) {
        this();
        if (vista == null) {
            throw new IllegalArgumentException(
                    "El panel de solicitudes no puede ser null.");
        }
        this.vista = vista;
        configurarEventos();
        actualizarVista();
    }

    private void configurarEventos() {

        vista.getBtnIniciarProcesamiento()
                .addActionListener(e -> iniciarDesdeVista());
        vista.getBtnEliminarSolicitud()
                .addActionListener(e -> eliminarDesdeVista());
    }

    public ArrayList<Solicitud> getSolicitudes() {
        return new ArrayList<>(solicitudes);
    }

    public Solicitud agregarSolicitud(
            TipoOperacion tipo,
            Integer cuentaOrigen,
            Integer cuentaDestino,
            String montoTexto) {
        if (isProcesando()) {
            throw new IllegalStateException(
                    "No se pueden agregar solicitudes durante el procesamiento.");
        }
        if (montoTexto == null || montoTexto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese el monto de la solicitud.");
        }
        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingrese un monto numerico valido.");
        }
        servicio.validarDatos(
                tipo,
                cuentaOrigen,
                cuentaDestino,
                monto
        );
        Solicitud solicitud = new Solicitud(
                consecutivo,
                tipo,
                cuentaOrigen,
                cuentaDestino,
                monto
        );
        solicitudes.add(solicitud);
        consecutivo++;
        actualizarVista();
        return solicitud;
    }

    public boolean eliminarSolicitud(int idSolicitud) {
        if (isProcesando()) {
            throw new IllegalStateException(
                    "No se pueden eliminar solicitudes durante el procesamiento.");
        }
        for (int i = 0; i < solicitudes.size(); i++) {
            Solicitud solicitud = solicitudes.get(i);
            if (solicitud.getIdSolicitud() == idSolicitud) {
                if (solicitud.getEstado()
                        != EstadoSolicitud.PENDIENTE) {
                    return false;
                }
                solicitudes.remove(i);
                actualizarVista();
                return true;
            }
        }
        return false;
    }

    public void iniciarProcesamiento(
            boolean pruebaConcurrencia,
            Runnable actualizarVista,
            Runnable finalizarProcesamiento) {
        if (isProcesando()) {
            throw new IllegalStateException(
                    "Ya existe un procesamiento en ejecucion.");
        }
        procesador.iniciar(
                getSolicitudes(),
                pruebaConcurrencia,
                actualizarVista,
                finalizarProcesamiento
        );
    }

    public void iniciarProcesamiento(boolean pruebaConcurrencia) {
        if (vista == null) {
            throw new IllegalStateException(
                    "El controlador no tiene una interfaz asociada.");
        }
        Runnable actualizar = () -> {
            actualizarVista();
        };
        Runnable finalizar = () -> {
            actualizarVista();
            vista.setProcesando(false);
        };
        iniciarProcesamiento(
                pruebaConcurrencia,
                actualizar,
                finalizar
        );
        vista.setProcesando(true);
        actualizarVista();
    }

    private void iniciarDesdeVista() {
        try {
        boolean pruebaConcurrencia =
                vista.isPruebaConcurrencia();
        if (pruebaConcurrencia) {
            validarPruebaConcurrencia();
        }
        iniciarProcesamiento(pruebaConcurrencia);
    } catch (IllegalStateException | IllegalArgumentException e) {
        JOptionPane.showMessageDialog(
                vista,
                e.getMessage(),
                "Procesamiento de solicitudes",
                JOptionPane.WARNING_MESSAGE
        );
    }
    }
    
    
private void validarPruebaConcurrencia() {
    ArrayList<Solicitud> pendientes = new ArrayList<>();
    for (Solicitud solicitud : solicitudes) {
        if (solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
            pendientes.add(solicitud);
        }
    }
    if (pendientes.size() != 2) {
        throw new IllegalArgumentException(
                "La prueba requiere exactamente dos solicitudes pendientes.");
    }
    Solicitud primera = pendientes.get(0);
    Solicitud segunda = pendientes.get(1);
    BigDecimal montoPrueba = new BigDecimal("10000");
    if (primera.getTipo() != TipoOperacion.RETIRO
            || segunda.getTipo() != TipoOperacion.RETIRO) {
        throw new IllegalArgumentException(
                "Ambas solicitudes deben ser retiros.");
    }
    if (primera.getCuentaOrigen() == null
            || !primera.getCuentaOrigen().equals(
                    segunda.getCuentaOrigen())) {
        throw new IllegalArgumentException(
                "Ambos retiros deben realizarse sobre la misma cuenta.");
    }
    if (primera.getMonto().compareTo(montoPrueba) != 0
            || segunda.getMonto().compareTo(montoPrueba) != 0) {
        throw new IllegalArgumentException(
                "Cada retiro debe ser de 10000 colones.");
    }
}


    private void eliminarDesdeVista() {
        Integer id = vista.obtenerIdSolicitudSeleccionada();
        if (id == null) {
            JOptionPane.showMessageDialog(
                    vista,
                    "Seleccione una solicitud para eliminar.",
                    "Eliminar solicitud",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        try {
            boolean eliminada = eliminarSolicitud(id);
            if (eliminada) {
                vista.limpiarSeleccion();
                actualizarVista();
            } else {
                JOptionPane.showMessageDialog(
                        vista,
                        "Solo se pueden eliminar solicitudes pendientes.",
                        "Eliminar solicitud",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    vista,
                    e.getMessage(),
                    "Eliminar solicitud",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void actualizarVista() {
        if (vista != null) {
            vista.cargarSolicitudes(getSolicitudes());
        }
    }

    public boolean isProcesando() {
        return procesador.isProcesando();
    }
}
