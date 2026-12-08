/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import modelo.enums.EstadoMovimiento;

/**
 *
 * @author kevin
 */
public class ResultadoOperacion {
    private EstadoMovimiento estado;
    private String detalle;

    public ResultadoOperacion(
            EstadoMovimiento estado,
            String detalle) {

        this.estado = estado;
        this.detalle = detalle;
    }

    public EstadoMovimiento getEstado() {
        return estado;
    }

    public String getDetalle() {
        return detalle;
    }
}
