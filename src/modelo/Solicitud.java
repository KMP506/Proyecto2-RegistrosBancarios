/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.math.BigDecimal;
import modelo.enums.TipoOperacion;
import modelo.enums.EstadoSolicitud;
/**
 *
 * @author kevin
 */
public class Solicitud {
  private int idSolicitud;
    private TipoOperacion tipo;
    private Integer cuentaOrigen;
    private Integer cuentaDestino;
    private BigDecimal monto;
    private EstadoSolicitud estado;
    private String resultado;
    private String hilo;

    public Solicitud(int idSolicitud,
            TipoOperacion tipo,
            Integer cuentaOrigen,
            Integer cuentaDestino,
            BigDecimal monto) {

        this.idSolicitud = idSolicitud;
        this.tipo = tipo;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.monto = monto;
        this.estado = EstadoSolicitud.PENDIENTE;
        this.resultado = "";
        this.hilo = "";
    }
    
    public int getIdSolicitud() {
        return idSolicitud;
    }

    public TipoOperacion getTipo() {
        return tipo;
    }

    public Integer getCuentaOrigen() {
        return cuentaOrigen;
    }

    public Integer getCuentaDestino() {
        return cuentaDestino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public String getResultado() {
        return resultado;
    }

    public String getHilo() {
        return hilo;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public void setHilo(String hilo) {
        this.hilo = hilo;
    }
}
