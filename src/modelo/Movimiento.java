/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import modelo.enums.TipoOperacion;
import modelo.enums.EstadoMovimiento;

/**
 *
 * @author matam
 */
public class Movimiento {

    private int idMovimiento;
    private Integer idCuentaOrigen;
    private Integer idCuentaDestino;
    private String cuentaOrigen;
    private String cuentaDestino;
    private TipoOperacion tipo;
    private BigDecimal monto;
    private LocalDateTime fecha;
    private EstadoMovimiento estado;
    private String detalle;

    public Movimiento() {
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Integer getIdCuentaOrigen() {
        return idCuentaOrigen;
    }

    public void setIdCuentaOrigen(Integer idCuentaOrigen) {
        this.idCuentaOrigen = idCuentaOrigen;
    }

    public Integer getIdCuentaDestino() {
        return idCuentaDestino;
    }

    public void setIdCuentaDestino(Integer idCuentaDestino) {
        this.idCuentaDestino = idCuentaDestino;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public void setCuentaOrigen(String cuentaOrigen) {
        this.cuentaOrigen = cuentaOrigen;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public void setCuentaDestino(String cuentaDestino) {
        this.cuentaDestino = cuentaDestino;
    }

    public String getTipo() {
        return tipo == null ? null : tipo.name();
    }

    public void setTipo(String tipo) {
        this.tipo = TipoOperacion.valueOf(tipo);
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado == null ? null : estado.name();
    }

    public void setEstado(String estado) {
        this.estado = EstadoMovimiento.valueOf(estado);
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}