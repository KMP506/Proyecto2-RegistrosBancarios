/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.hilos;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.SwingUtilities;
import modelo.Solicitud;
import modelo.enums.EstadoSolicitud;
/**
 *
 * @author kevin
 */
public class ProcesadorSolicitudes {
   private volatile boolean procesando;

    public ProcesadorSolicitudes() {
        this.procesando = false;
    }

    public synchronized void iniciar(
            ArrayList<Solicitud> solicitudes,
            boolean pruebaConcurrencia,
            Runnable actualizarVista,
            Runnable finalizarProcesamiento) {
        if (procesando) {
            throw new IllegalStateException(
                    "Ya existe un procesamiento en ejecucion.");
        }
        if (solicitudes == null || solicitudes.isEmpty()) {
            throw new IllegalStateException(
                    "No existen solicitudes para procesar.");
        }
        ConcurrentLinkedQueue<Solicitud> cola =
                new ConcurrentLinkedQueue<>();
        for (Solicitud solicitud : solicitudes) {
            if (solicitud != null
                    && solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
                cola.offer(solicitud);
            }
        }
        if (cola.isEmpty()) {
            throw new IllegalStateException(
                    "No existen solicitudes pendientes.");
        }
        if (pruebaConcurrencia && cola.size() < 2) {
            throw new IllegalArgumentException(
                    "La prueba de concurrencia necesita al menos dos solicitudes pendientes.");
        }
        CountDownLatch inicioPrueba = null;
        if (pruebaConcurrencia) {
            inicioPrueba = new CountDownLatch(2);
        }
        AtomicInteger trabajadoresRestantes = new AtomicInteger(2);
        procesando = true;
        Runnable finalizarTrabajador = () -> {
            if (trabajadoresRestantes.decrementAndGet() == 0) {
                procesando = false;
                SwingUtilities.invokeLater(() -> {
                    if (actualizarVista != null) {
                        actualizarVista.run();
                    }
                    if (finalizarProcesamiento != null) {
                        finalizarProcesamiento.run();
                    }
                });
            }
        };
        HiloTrabajador trabajador1 = new HiloTrabajador(
                "HiloTrabajador-1",
                cola,
                actualizarVista,
                inicioPrueba,
                finalizarTrabajador
        );
        HiloTrabajador trabajador2 = new HiloTrabajador(
                "HiloTrabajador-2",
                cola,
                actualizarVista,
                inicioPrueba,
                finalizarTrabajador
        );
        trabajador1.start();
        trabajador2.start();
    }
    
    public boolean isProcesando() {
        return procesando;
    }  
}
