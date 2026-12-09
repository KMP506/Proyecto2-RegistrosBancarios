/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.hilos;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

import modelo.Solicitud;
import modelo.ResultadoOperacion;
import modelo.enums.EstadoSolicitud;
import modelo.enums.EstadoMovimiento;
import modelo.servicio.OperacionBancariaServicio;
/**
 *
 * @author kevin
 */
public class HiloTrabajador extends Thread {
     private final ConcurrentLinkedQueue<Solicitud> cola;
    private final OperacionBancariaServicio servicio;
    private final Runnable actualizarVista;
    private final CountDownLatch inicioPrueba;
    private final Runnable finalizarTrabajador;

    // Constructor
    public HiloTrabajador(
            String nombre,
            ConcurrentLinkedQueue<Solicitud> cola,
            Runnable actualizarVista,
            CountDownLatch inicioPrueba,
            Runnable finalizarTrabajador) {
        super(nombre);
        this.cola = cola;
        this.servicio = new OperacionBancariaServicio();
        this.actualizarVista = actualizarVista;
        this.inicioPrueba = inicioPrueba;
        this.finalizarTrabajador = finalizarTrabajador;
    }

    @Override
    public void run() {
        try {
            Solicitud solicitud;
            while (!Thread.currentThread().isInterrupted()
                    && (solicitud = cola.poll()) != null) {
                boolean continuar = procesarSolicitud(solicitud);
                if (!continuar) {
                    break;
                }
            }
        } finally {
            if (finalizarTrabajador != null) {
                finalizarTrabajador.run();
            }
        }
    }
    private boolean procesarSolicitud(Solicitud solicitud) {

        solicitud.setHilo(getName());
        solicitud.setEstado(EstadoSolicitud.PROCESANDO);
        solicitud.setResultado("Procesando solicitud...");
        actualizarVista();
        try {
            if (inicioPrueba != null) {

                inicioPrueba.countDown();
                
                if (!inicioPrueba.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException(
                            "No fue posible coordinar los hilos.");
                }
            }
            ResultadoOperacion resultado = servicio.ejecutar(
                    solicitud.getTipo(),
                    solicitud.getCuentaOrigen(),
                    solicitud.getCuentaDestino(),
                    solicitud.getMonto(),
                    false
            );
            if (resultado == null) {
                throw new IllegalStateException(
                        "No se obtuvo un resultado de la operacion.");
            }
            if (resultado.getEstado() == EstadoMovimiento.APLICADO) {
                solicitud.setEstado(EstadoSolicitud.APLICADA);
            } else if (resultado.getEstado()
                    == EstadoMovimiento.RECHAZADO) {
                solicitud.setEstado(EstadoSolicitud.RECHAZADA);
            } else {
                solicitud.setEstado(EstadoSolicitud.ERROR);
            }
            solicitud.setResultado(resultado.getDetalle());
        } catch (InterruptedException e) {
            solicitud.setEstado(EstadoSolicitud.ERROR);
            solicitud.setResultado(
                    "Procesamiento interrumpido: " + e.getMessage()
            );
            Thread.currentThread().interrupt();
            actualizarVista();
            return false;
        } catch (IllegalArgumentException e) {
            solicitud.setEstado(EstadoSolicitud.RECHAZADA);
            solicitud.setResultado(e.getMessage());
        } catch (SQLException e) {
            solicitud.setEstado(EstadoSolicitud.ERROR);
            solicitud.setResultado(
                    "Error de base de datos: " + e.getMessage()
            );
        } catch (RuntimeException e) {
            solicitud.setEstado(EstadoSolicitud.ERROR);
            solicitud.setResultado(
                    "Error durante el procesamiento: " + e.getMessage()
            );
        }
        actualizarVista();
        return true;
    }

    private void actualizarVista() {
        if (actualizarVista != null) {
            SwingUtilities.invokeLater(actualizarVista);
        }
    }
}
